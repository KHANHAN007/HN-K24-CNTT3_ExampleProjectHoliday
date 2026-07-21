package com.cinemabooking.dto;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class BookingSession implements Serializable {
    private Long showtimeId;
    private List<String> seatIds = new ArrayList<>();
    private BigDecimal totalPrice = BigDecimal.ZERO;
}
