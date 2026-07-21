package com.cinemabooking.service;

import com.cinemabooking.dto.BookingSession;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class VnpayPendingPaymentService {

    private static final long EXPIRY_MINUTES = 20;

    private final Map<String, PendingPayment> pendingPayments = new ConcurrentHashMap<>();

    public void save(String txnRef, Long userId, BookingSession session) {
        BookingSession snapshot = new BookingSession();
        snapshot.setShowtimeId(session.getShowtimeId());
        snapshot.setSeatIds(new ArrayList<>(session.getSeatIds()));
        snapshot.setTotalPrice(session.getTotalPrice());
        pendingPayments.put(txnRef, new PendingPayment(userId, snapshot, LocalDateTime.now().plusMinutes(EXPIRY_MINUTES)));
    }

    public PendingPayment consume(String txnRef) {
        PendingPayment pendingPayment = pendingPayments.remove(txnRef);
        if (pendingPayment == null || pendingPayment.expiresAt().isBefore(LocalDateTime.now())) {
            return null;
        }
        return pendingPayment;
    }

    public record PendingPayment(Long userId, BookingSession session, LocalDateTime expiresAt) {
    }
}
