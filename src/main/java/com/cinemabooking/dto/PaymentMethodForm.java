package com.cinemabooking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentMethodForm {
    @NotBlank(message = "Vui lòng chọn phương thức thanh toán")
    @Pattern(
        regexp = "^(VietQR|VnPay|Viettel Money|Payoo)$",
        message = "Phương thức thanh toán không hợp lệ"
    )
    private String paymentMethod;
}
