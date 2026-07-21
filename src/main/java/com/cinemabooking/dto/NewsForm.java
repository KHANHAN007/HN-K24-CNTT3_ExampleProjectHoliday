package com.cinemabooking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class NewsForm {
    private Long id;

    @NotBlank(message = "Vui lòng nhập tiêu đề")
    @Size(max = 255, message = "Tiêu đề không được vượt quá 255 ký tự")
    private String title;

    @Size(max = 255, message = "Slug không được vượt quá 255 ký tự")
    private String slug;

    @Size(max = 1000, message = "Tóm tắt không được vượt quá 1000 ký tự")
    private String summary;

    @NotBlank(message = "Vui lòng nhập nội dung")
    @Size(max = 10000, message = "Nội dung không được vượt quá 10000 ký tự")
    private String content;

    @Size(max = 255, message = "Tác giả không được vượt quá 255 ký tự")
    private String author;

    @Size(max = 255, message = "Danh mục không được vượt quá 255 ký tự")
    private String category;

    @Size(max = 1000, message = "URL hình ảnh không được vượt quá 1000 ký tự")
    private String imageUrl;

    private MultipartFile imageFile;

    @Pattern(regexp = "^(published|draft|hidden)$", message = "Trạng thái tin tức không hợp lệ")
    private String status = "published";
}
