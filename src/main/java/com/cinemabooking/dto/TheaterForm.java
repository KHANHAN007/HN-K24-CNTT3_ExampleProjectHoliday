package com.cinemabooking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class TheaterForm {
    private Long id;

    @NotBlank(message = "Vui lòng nhập tên rạp")
    @Size(max = 255, message = "Tên rạp không được vượt quá 255 ký tự")
    private String name;

    @NotBlank(message = "Vui lòng nhập địa chỉ")
    @Size(max = 1000, message = "Địa chỉ không được vượt quá 1000 ký tự")
    private String address;

    @NotBlank(message = "Vui lòng chọn thành phố")
    private String city;

    @NotBlank(message = "Vui lòng nhập số điện thoại")
    @Pattern(regexp = "^[0-9]{10,11}$", message = "Số điện thoại phải có 10 đến 11 chữ số")
    private String phone;

    private List<String> facilities = new ArrayList<>();

    @Pattern(regexp = "^(active|inactive)$", message = "Trạng thái rạp không hợp lệ")
    private String status = "active";
}
