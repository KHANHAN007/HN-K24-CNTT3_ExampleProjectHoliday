package com.cinemabooking.dto;

import java.math.BigDecimal;

public record SeatView(
    String id,
    String row,
    int number,
    String type,
    String status,
    BigDecimal price
) {
}
