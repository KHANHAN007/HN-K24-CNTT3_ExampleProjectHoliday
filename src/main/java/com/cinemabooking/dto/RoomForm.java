package com.cinemabooking.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoomForm {
    private Long id;

    @NotNull(message = "Vui lòng chọn rạp")
    private Long theaterId;

    @NotBlank(message = "Vui lòng nhập tên phòng chiếu")
    private String name;

    @NotBlank(message = "Vui lòng chọn loại phòng")
    private String type = "Standard";

    @NotNull(message = "Vui lòng nhập số hàng ghế")
    @Min(value = 1, message = "Số hàng ghế phải lớn hơn 0")
    private Integer rows;

    @NotNull(message = "Vui lòng nhập số ghế mỗi hàng")
    @Min(value = 1, message = "Số ghế mỗi hàng phải lớn hơn 0")
    private Integer seatsPerRow;

    @Pattern(regexp = "^(active|inactive)$", message = "Trạng thái phòng chiếu không hợp lệ")
    private String status = "active";
}
