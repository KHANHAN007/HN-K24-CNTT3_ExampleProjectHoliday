package com.cinemabooking.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {
    };

    private final byte[] secret;
    private final long expirationSeconds;

    public JwtService(
        @Value("${app.jwt.secret:${JWT_SECRET:change-this-secret-in-production}}") String secret,
        @Value("${app.jwt.expiration-seconds:${JWT_EXPIRATION_SECONDS:86400}}") long expirationSeconds
    ) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.expirationSeconds = expirationSeconds;
    }

    public String generateToken(String subject, String role) {
        Instant now = Instant.now();
        Map<String, Object> header = new LinkedHashMap<>();
        header.put("alg", "HS256");
        header.put("typ", "JWT");

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", subject);
        payload.put("role", role);
        payload.put("iat", now.getEpochSecond());
        payload.put("exp", now.plusSeconds(expirationSeconds).getEpochSecond());

        String unsigned = encodeJson(header) + "." + encodeJson(payload);
        return unsigned + "." + base64Url(hmac(unsigned));
    }

    public String extractSubject(String token) {
        return (String) readPayload(token).get("sub");
    }

    public boolean isValid(String token, String expectedSubject) {
        try {
            String[] parts = split(token);
            String unsigned = parts[0] + "." + parts[1];
            String expectedSignature = base64Url(hmac(unsigned));
            if (!constantTimeEquals(expectedSignature, parts[2])) {
                return false;
            }
            Map<String, Object> payload = readPayload(token);
            Object subject = payload.get("sub");
            Object exp = payload.get("exp");
            return expectedSubject.equals(subject) && exp instanceof Number number && number.longValue() > Instant.now().getEpochSecond();
        } catch (RuntimeException ex) {
            return false;
        }
    }

    private Map<String, Object> readPayload(String token) {
        try {
            String[] parts = split(token);
            byte[] json = Base64.getUrlDecoder().decode(parts[1]);
            return OBJECT_MAPPER.readValue(json, MAP_TYPE);
        } catch (Exception ex) {
            throw new IllegalArgumentException("JWT không hợp lệ", ex);
        }
    }

    private String[] split(String token) {
        if (token == null) {
            throw new IllegalArgumentException("JWT rỗng");
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new IllegalArgumentException("JWT không đúng định dạng");
        }
        return parts;
    }

    private String encodeJson(Map<String, Object> value) {
        try {
            return base64Url(OBJECT_MAPPER.writeValueAsBytes(value));
        } catch (Exception ex) {
            throw new IllegalStateException("Không thể tạo JWT", ex);
        }
    }

    private byte[] hmac(String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
        } catch (Exception ex) {
            throw new IllegalStateException("Không thể ký JWT", ex);
        }
    }

    private String base64Url(byte[] value) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value);
    }

    private boolean constantTimeEquals(String left, String right) {
        return MessageDigestProxy.isEqual(left.getBytes(StandardCharsets.UTF_8), right.getBytes(StandardCharsets.UTF_8));
    }

    private static final class MessageDigestProxy {
        private static boolean isEqual(byte[] left, byte[] right) {
            return java.security.MessageDigest.isEqual(left, right);
        }
    }
}
