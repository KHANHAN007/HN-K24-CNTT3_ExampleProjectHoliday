package com.cinemabooking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GenreForm {
    private Long id;

    @NotBlank(message = "Vui lòng nhập tên thể loại")
    @Size(max = 255, message = "Tên thể loại không được vượt quá 255 ký tự")
    private String name;

    @Size(max = 1000, message = "Mô tả không được vượt quá 1000 ký tự")
    private String description;
}
