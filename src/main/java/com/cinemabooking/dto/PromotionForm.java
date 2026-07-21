package com.cinemabooking.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class PromotionForm {
    private Long id;

    @NotBlank(message = "Vui lòng nhập tiêu đề")
    @Size(max = 255, message = "Tiêu đề không được vượt quá 255 ký tự")
    private String title;

    @Size(max = 1000, message = "Mô tả không được vượt quá 1000 ký tự")
    private String description;

    @DecimalMin(value = "0.0", message = "Giá trị giảm không được âm")
    private BigDecimal discount = BigDecimal.ZERO;

    @Pattern(regexp = "^(percent|amount|gift)$", message = "Loại khuyến mãi không hợp lệ")
    private String discountType = "percent";

    private LocalDateTime validFrom;

    private LocalDateTime validTo;

    @Size(max = 1000, message = "URL hình ảnh không được vượt quá 1000 ký tự")
    private String imageUrl;

    private MultipartFile imageFile;

    @Size(max = 2000, message = "Điều kiện không được vượt quá 2000 ký tự")
    private String terms;

    @Pattern(regexp = "^(active|inactive)$", message = "Trạng thái khuyến mãi không hợp lệ")
    private String status = "active";
}
