package com.cinemabooking.service;

import com.cinemabooking.model.BookingStatus;
import com.cinemabooking.model.Screen;
import com.cinemabooking.exception.BusinessException;
import com.cinemabooking.repository.BookingRepository;
import com.cinemabooking.repository.ScreenRepository;
import com.cinemabooking.repository.ShowtimeRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.List;

@Service
public class ScreenService {

    private final ScreenRepository screenRepository;
    private final ShowtimeRepository showtimeRepository;
    private final BookingRepository bookingRepository;

    public ScreenService(
        ScreenRepository screenRepository,
        ShowtimeRepository showtimeRepository,
        BookingRepository bookingRepository
    ) {
        this.screenRepository = screenRepository;
        this.showtimeRepository = showtimeRepository;
        this.bookingRepository = bookingRepository;
    }

    public List<Screen> findAll() {
        return screenRepository.findAll();
    }

    public Screen get(Long id) {
        return screenRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy phòng chiếu"));
    }

    @Transactional
    public void delete(Long id) {
        Screen screen = get(id);
        if (bookingRepository.existsByShowtimeScreenIdAndBookingStatusIn(id, EnumSet.of(BookingStatus.PAID, BookingStatus.PENDING))) {
            throw new BusinessException("Không thể xóa phòng này vì đã có booking/vé đang hoạt động.");
        }
        if (bookingRepository.existsByShowtimeScreenId(id)) {
            throw new BusinessException("Không thể xóa phòng này vì đã có lịch sử đặt vé.");
        }
        if (showtimeRepository.existsByScreenId(id)) {
            throw new BusinessException("Không thể xóa phòng này vì đã có suất chiếu.");
        }
        screenRepository.delete(screen);
    }
}
