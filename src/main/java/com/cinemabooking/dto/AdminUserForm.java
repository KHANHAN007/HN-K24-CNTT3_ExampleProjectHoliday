package com.cinemabooking.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminUserForm {
    @NotNull(message = "Không tìm thấy người dùng cần cập nhật")
    private Long id;

    @Size(max = 255, message = "Họ tên không được vượt quá 255 ký tự")
    private String fullName;

    @Size(max = 30, message = "Số điện thoại không được vượt quá 30 ký tự")
    private String phone;

    @Pattern(regexp = "^(ROLE_ADMIN|ROLE_USER)$", message = "Vai trò không hợp lệ")
    private String role = "ROLE_USER";

    @Pattern(regexp = "^(bronze|silver|gold|platinum)?$", message = "Hạng thành viên không hợp lệ")
    private String membershipLevel = "bronze";

    @Pattern(regexp = "^(ACTIVE|INACTIVE|LOCKED)$", message = "Trạng thái tài khoản không hợp lệ")
    private String status = "ACTIVE";
}
