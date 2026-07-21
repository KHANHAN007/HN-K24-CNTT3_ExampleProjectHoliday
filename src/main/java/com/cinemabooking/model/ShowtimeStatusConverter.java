package com.cinemabooking.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Locale;

@Converter(autoApply = false)
public class ShowtimeStatusConverter implements AttributeConverter<ShowtimeStatus, String> {
    @Override
    public String convertToDatabaseColumn(ShowtimeStatus status) {
        return status == null ? ShowtimeStatus.UPCOMING.name() : status.name();
    }

    @Override
    public ShowtimeStatus convertToEntityAttribute(String value) {
        if (value == null || value.isBlank()) {
            return ShowtimeStatus.UPCOMING;
        }
        return switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "now_showing", "now-showing", "active" -> ShowtimeStatus.NOW_SHOWING;
            case "ended", "inactive" -> ShowtimeStatus.ENDED;
            case "sold_out", "sold-out" -> ShowtimeStatus.SOLD_OUT;
            case "cancelled", "canceled" -> ShowtimeStatus.CANCELLED;
            default -> ShowtimeStatus.UPCOMING;
        };
    }
}
