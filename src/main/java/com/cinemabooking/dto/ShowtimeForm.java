package com.cinemabooking.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Getter
@Setter
public class ShowtimeForm {
    private Long id;

    @NotNull(message = "Vui lòng chọn phim")
    private Long movieId;

    @NotNull(message = "Vui lòng chọn rạp")
    private Long theaterId;

    @NotNull(message = "Vui lòng chọn phòng chiếu")
    private Long screenId;

    @NotNull(message = "Vui lòng chọn ngày chiếu")
    private LocalDate date;

    @NotNull(message = "Vui lòng chọn giờ chiếu")
    private LocalTime time;

    @Min(value = 0, message = "Thời gian dọn phòng không được âm")
    private Integer cleaningTimeMinutes = 15;

    @NotBlank(message = "Vui lòng chọn định dạng")
    @Pattern(regexp = "^(2D|3D|IMAX|4DX)$", message = "Định dạng không hợp lệ")
    private String format = "2D";

    @NotBlank(message = "Vui lòng chọn ngôn ngữ")
    private String language = "Phụ đề Việt";

    @NotNull(message = "Vui lòng nhập giá vé")
    @DecimalMin(value = "0.0", inclusive = true, message = "Giá vé không được âm")
    private BigDecimal price = BigDecimal.valueOf(80000);

    @Min(value = 0, message = "Số ghế trống không được âm")
    private Integer availableSeats;

    @Min(value = 1, message = "Tổng số ghế phải lớn hơn 0")
    private Integer totalSeats;

    @Pattern(regexp = "^(UPCOMING|NOW_SHOWING|ENDED|SOLD_OUT|CANCELLED)$", message = "Trạng thái suất chiếu không hợp lệ")
    private String status = "UPCOMING";

    @AssertTrue(message = "Số ghế trống không được lớn hơn tổng số ghế")
    public boolean isSeatCapacityValid() {
        return availableSeats == null || totalSeats == null || availableSeats <= totalSeats;
    }

    @AssertTrue(message = "Thời gian chiếu phải nằm trong tương lai")
    public boolean isStartDateTimeFuture() {
        return date == null || time == null || LocalDateTime.of(date, time).isAfter(LocalDateTime.now());
    }
}
