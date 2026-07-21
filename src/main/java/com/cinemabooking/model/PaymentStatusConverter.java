package com.cinemabooking.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Locale;

@Converter(autoApply = false)
public class PaymentStatusConverter implements AttributeConverter<PaymentStatus, String> {
    @Override
    public String convertToDatabaseColumn(PaymentStatus status) {
        return status == null ? PaymentStatus.PENDING.name() : status.name();
    }

    @Override
    public PaymentStatus convertToEntityAttribute(String value) {
        if (value == null || value.isBlank()) {
            return PaymentStatus.PENDING;
        }
        return switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "success", "paid", "completed" -> PaymentStatus.SUCCESS;
            case "failed", "failure" -> PaymentStatus.FAILED;
            case "refunded", "refund" -> PaymentStatus.REFUNDED;
            case "cancelled", "canceled" -> PaymentStatus.CANCELLED;
            default -> PaymentStatus.PENDING;
        };
    }
}
