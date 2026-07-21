package com.cinemabooking.service;

import com.cinemabooking.model.BookingStatus;
import com.cinemabooking.model.Theater;
import com.cinemabooking.dto.TheaterForm;
import com.cinemabooking.exception.BusinessException;
import com.cinemabooking.repository.BookingRepository;
import com.cinemabooking.repository.ScreenRepository;
import com.cinemabooking.repository.ShowtimeRepository;
import com.cinemabooking.repository.TheaterRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

@Service
public class TheaterService {

    private final TheaterRepository theaterRepository;
    private final ScreenRepository screenRepository;
    private final ShowtimeRepository showtimeRepository;
    private final BookingRepository bookingRepository;

    public TheaterService(
        TheaterRepository theaterRepository,
        ScreenRepository screenRepository,
        ShowtimeRepository showtimeRepository,
        BookingRepository bookingRepository
    ) {
        this.theaterRepository = theaterRepository;
        this.screenRepository = screenRepository;
        this.showtimeRepository = showtimeRepository;
        this.bookingRepository = bookingRepository;
    }

    public List<Theater> findAll() {
        return theaterRepository.findAll();
    }

    public Page<Theater> searchAdmin(String query, Pageable pageable) {
        return theaterRepository.searchAdmin(query, pageable);
    }

    public List<Theater> findActiveByCity(String city) {
        return theaterRepository.findByCityAndStatusOrderByName(city, "active");
    }

    public Theater get(Long id) {
        return theaterRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy rạp"));
    }

    @Transactional
    public Theater save(TheaterForm form) {
        Theater theater = form.getId() == null
            ? new Theater()
            : theaterRepository.findById(form.getId()).orElseThrow(() -> new EntityNotFoundException("Không tìm thấy rạp"));

        theater.setName(form.getName());
        theater.setAddress(form.getAddress());
        theater.setCity(form.getCity());
        theater.setPhone(form.getPhone());
        theater.setFacilities(form.getFacilities() == null ? new ArrayList<>() : new ArrayList<>(form.getFacilities()));
        theater.setStatus(form.getStatus());
        return theaterRepository.save(theater);
    }

    @Transactional
    public void delete(Long id) {
        Theater theater = get(id);
        if (bookingRepository.existsByShowtimeTheaterIdAndBookingStatusIn(id, EnumSet.of(BookingStatus.PAID, BookingStatus.PENDING))) {
            throw new BusinessException("Không thể xóa rạp này vì đã có booking/vé đang hoạt động.");
        }
        if (bookingRepository.existsByShowtimeTheaterId(id)) {
            throw new BusinessException("Không thể xóa rạp này vì đã có lịch sử đặt vé.");
        }
        if (showtimeRepository.existsByTheaterId(id)) {
            throw new BusinessException("Không thể xóa rạp này vì đã có suất chiếu.");
        }
        if (screenRepository.existsByTheaterId(id)) {
            throw new BusinessException("Không thể xóa rạp này vì còn phòng chiếu thuộc rạp.");
        }
        theaterRepository.delete(theater);
    }

    public TheaterForm toForm(Theater theater) {
        TheaterForm form = new TheaterForm();
        form.setId(theater.getId());
        form.setName(theater.getName());
        form.setAddress(theater.getAddress());
        form.setCity(theater.getCity());
        form.setPhone(theater.getPhone());
        form.setFacilities(theater.getFacilities() == null ? List.of() : new ArrayList<>(theater.getFacilities()));
        form.setStatus(theater.getStatus());
        return form;
    }
}
