package com.cinemabooking.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Locale;

@Converter(autoApply = false)
public class BookingStatusConverter implements AttributeConverter<BookingStatus, String> {
    @Override
    public String convertToDatabaseColumn(BookingStatus status) {
        return status == null ? BookingStatus.PENDING.name() : status.name();
    }

    @Override
    public BookingStatus convertToEntityAttribute(String value) {
        if (value == null || value.isBlank()) {
            return BookingStatus.PENDING;
        }
        return switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "paid", "confirmed", "completed", "success" -> BookingStatus.PAID;
            case "cancelled", "canceled" -> BookingStatus.CANCELLED;
            case "failed", "failure" -> BookingStatus.FAILED;
            default -> BookingStatus.PENDING;
        };
    }
}
