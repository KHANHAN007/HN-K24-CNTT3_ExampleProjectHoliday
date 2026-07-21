package com.cinemabooking.service;

import com.cinemabooking.dto.BookingSession;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.TreeMap;

@Service
public class VnpayService {

    private static final String VERSION = "2.1.0";
    private static final String COMMAND = "pay";
    private static final String ORDER_TYPE = "other";
    private static final ZoneId VNPAY_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter VNPAY_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final String paymentUrl;
    private final String tmnCode;
    private final String hashSecret;

    public VnpayService(
        @Value("${vnpay.url:https://sandbox.vnpayment.vn/paymentv2/vpcpay.html}") String paymentUrl,
        @Value("${vnpay.tmn-code:CWTCQ71Q}") String tmnCode,
        @Value("${vnpay.hash-secret:MNYSJSSI8VVXY7ODCWVJVY1YYVGJYL1I}") String hashSecret
    ) {
        this.paymentUrl = paymentUrl;
        this.tmnCode = tmnCode;
        this.hashSecret = hashSecret;
    }

    public String createPaymentUrl(BookingSession session, HttpServletRequest request, String txnRef) {
        LocalDateTime now = LocalDateTime.now(VNPAY_ZONE);
        String returnUrl = ServletUriComponentsBuilder.fromRequestUri(request)
            .replacePath("/payment/vnpay-return")
            .replaceQuery(null)
            .build()
            .toUriString();

        Map<String, String> params = new TreeMap<>();
        params.put("vnp_Version", VERSION);
        params.put("vnp_Command", COMMAND);
        params.put("vnp_TmnCode", tmnCode);
        params.put("vnp_Amount", toVnpAmount(session.getTotalPrice()));
        params.put("vnp_CurrCode", "VND");
        params.put("vnp_TxnRef", txnRef);
        params.put("vnp_OrderInfo", "Thanh toan dat ve " + txnRef);
        params.put("vnp_OrderType", ORDER_TYPE);
        params.put("vnp_Locale", "vn");
        params.put("vnp_ReturnUrl", returnUrl);
        params.put("vnp_IpAddr", getClientIp(request));
        params.put("vnp_CreateDate", now.format(VNPAY_DATE_FORMAT));
        params.put("vnp_ExpireDate", now.plusMinutes(15).format(VNPAY_DATE_FORMAT));

        String query = buildQuery(params);
        String secureHash = hmacSHA512(hashSecret, query);
        return paymentUrl + "?" + query + "&vnp_SecureHash=" + secureHash;
    }

    public boolean isValidSignature(Map<String, String> requestParams) {
        String receivedHash = requestParams.get("vnp_SecureHash");
        if (receivedHash == null || receivedHash.isBlank()) {
            return false;
        }

        Map<String, String> signedParams = new TreeMap<>();
        requestParams.forEach((key, value) -> {
            if (key != null
                && value != null
                && !value.isBlank()
                && !"vnp_SecureHash".equals(key)
                && !"vnp_SecureHashType".equals(key)) {
                signedParams.put(key, value);
            }
        });

        String calculatedHash = hmacSHA512(hashSecret, buildQuery(signedParams));
        return calculatedHash.equalsIgnoreCase(receivedHash);
    }

    public boolean isSuccessful(Map<String, String> requestParams) {
        return "00".equals(requestParams.get("vnp_ResponseCode"))
            && "00".equals(requestParams.get("vnp_TransactionStatus"));
    }

    public boolean isExpectedAmount(Map<String, String> requestParams, BookingSession session) {
        return toVnpAmount(session.getTotalPrice()).equals(requestParams.get("vnp_Amount"));
    }

    public String buildTxnRef() {
        return "VNP" + System.currentTimeMillis();
    }

    private String buildQuery(Map<String, String> params) {
        StringBuilder query = new StringBuilder();
        params.forEach((key, value) -> {
            if (value == null || value.isBlank()) {
                return;
            }
            if (query.length() > 0) {
                query.append("&");
            }
            query.append(encode(key)).append("=").append(encode(value));
        });
        return query.toString();
    }

    private String toVnpAmount(BigDecimal amount) {
        return amount.setScale(0, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100))
            .toPlainString();
    }

    private String getClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-FORWARDED-FOR");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.US_ASCII);
    }

    private String hmacSHA512(String key, String data) {
        try {
            Mac hmac512 = Mac.getInstance("HmacSHA512");
            SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
            hmac512.init(secretKeySpec);
            byte[] result = hmac512.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(result.length * 2);
            for (byte b : result) {
                hex.append(String.format("%02x", b & 0xff));
            }
            return hex.toString();
        } catch (Exception ex) {
            throw new IllegalStateException("Không thể tạo chữ ký VNPAY", ex);
        }
    }
}
