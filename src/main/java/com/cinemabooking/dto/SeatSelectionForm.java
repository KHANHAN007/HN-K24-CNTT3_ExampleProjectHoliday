package com.cinemabooking.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class SeatSelectionForm {

    @NotEmpty(message = "Vui lòng chọn ít nhất một ghế")
    private List<String> seatIds = new ArrayList<>();
}
