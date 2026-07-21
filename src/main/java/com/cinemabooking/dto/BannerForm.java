package com.cinemabooking.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class BannerForm {
    private Long id;

    @NotBlank(message = "Vui lòng chọn loại banner")
    @Pattern(regexp = "^(movie|event)$", message = "Loại banner không hợp lệ")
    private String type = "movie";

    private Long movieId;

    @Size(max = 255, message = "Tiêu đề không được vượt quá 255 ký tự")
    private String title;

    @Size(max = 1000, message = "URL hình ảnh không được vượt quá 1000 ký tự")
    private String imageUrl;

    private MultipartFile imageFile;

    @Size(max = 1000, message = "Link không được vượt quá 1000 ký tự")
    private String link;

    @Min(value = 0, message = "Thứ tự hiển thị không được âm")
    private Integer displayOrder = 1;

    @Pattern(regexp = "^(active|inactive)$", message = "Trạng thái banner không hợp lệ")
    private String status = "active";

    @AssertTrue(message = "Banner phim phải chọn phim")
    public boolean isMovieBannerValid() {
        return !"movie".equals(type) || movieId != null;
    }

    @AssertTrue(message = "Banner sự kiện phải có tiêu đề hoặc hình ảnh")
    public boolean isEventBannerValid() {
        return !"event".equals(type)
            || hasText(title)
            || hasText(imageUrl)
            || (imageFile != null && !imageFile.isEmpty());
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
