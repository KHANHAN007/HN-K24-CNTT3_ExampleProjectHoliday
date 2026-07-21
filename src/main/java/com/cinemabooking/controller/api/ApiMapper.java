package com.cinemabooking.controller.api;

import com.cinemabooking.model.AppUser;
import com.cinemabooking.model.Banner;
import com.cinemabooking.model.Booking;
import com.cinemabooking.model.BookingStatus;
import com.cinemabooking.model.Genre;
import com.cinemabooking.model.Movie;
import com.cinemabooking.model.News;
import com.cinemabooking.model.Payment;
import com.cinemabooking.model.PaymentStatus;
import com.cinemabooking.model.Promotion;
import com.cinemabooking.model.Screen;
import com.cinemabooking.model.SeatStatus;
import com.cinemabooking.model.Showtime;
import com.cinemabooking.model.ShowtimeStatus;
import com.cinemabooking.model.Theater;
import com.cinemabooking.dto.SeatView;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class ApiMapper {

    private ApiMapper() {
    }

    static Map<String, Object> genre(Genre genre) {
        return map(
            "id", genre.getId(),
            "name", value(genre.getName()),
            "slug", value(genre.getSlug()),
            "description", value(genre.getDescription())
        );
    }

    static Map<String, Object> movie(Movie movie) {
        return map(
            "id", movie.getId(),
            "title", value(movie.getTitle()),
            "englishTitle", value(movie.getEnglishTitle()),
            "description", value(movie.getDescription()),
            "director", value(movie.getDirector()),
            "cast", movie.getCastMembers() == null ? List.of() : movie.getCastMembers(),
            "genreIds", movie.getGenres() == null ? List.of() : movie.getGenres().stream().map(Genre::getId).toList(),
            "duration", number(movie.getDuration()),
            "releaseDate", date(movie.getReleaseDate()),
            "rating", value(movie.getRating()),
            "language", value(movie.getLanguage()),
            "poster", value(movie.getPosterUrl()),
            "posterUrl", value(movie.getPosterUrl()),
            "banner", value(movie.getBannerUrl()),
            "bannerUrl", value(movie.getBannerUrl()),
            "logo", value(movie.getLogoUrl()),
            "logoUrl", value(movie.getLogoUrl()),
            "trailer", value(movie.getTrailerUrl()),
            "trailerUrl", value(movie.getTrailerUrl()),
            "status", value(movie.getStatus()),
            "views", number(movie.getViews()),
            "createdAt", instant(movie.getCreatedAt()),
            "updatedAt", instant(movie.getUpdatedAt())
        );
    }

    static Map<String, Object> theater(Theater theater) {
        return map(
            "id", theater.getId(),
            "name", value(theater.getName()),
            "address", value(theater.getAddress()),
            "city", value(theater.getCity()),
            "phone", value(theater.getPhone()),
            "facilities", theater.getFacilities() == null ? List.of() : theater.getFacilities(),
            "coordinates", Map.of("lat", theater.getLatitude() == null ? 0 : theater.getLatitude(), "lng", theater.getLongitude() == null ? 0 : theater.getLongitude()),
            "status", value(theater.getStatus()),
            "createdAt", instant(theater.getCreatedAt())
        );
    }

    static Map<String, Object> screen(Screen screen) {
        return map(
            "id", screen.getId(),
            "theaterId", screen.getTheater() == null ? null : screen.getTheater().getId(),
            "name", value(screen.getName()),
            "type", value(screen.getType()),
            "rows", number(screen.getRows()),
            "seatsPerRow", number(screen.getSeatsPerRow()),
            "totalSeats", number(screen.getTotalSeats()),
            "status", value(screen.getStatus())
        );
    }

    static Map<String, Object> showtime(Showtime showtime) {
        return map(
            "id", showtime.getId(),
            "movieId", showtime.getMovie() == null ? null : showtime.getMovie().getId(),
            "movieTitle", showtime.getMovie() == null ? "" : value(showtime.getMovie().getTitle()),
            "theaterId", showtime.getTheater() == null ? null : showtime.getTheater().getId(),
            "theaterName", showtime.getTheater() == null ? "" : value(showtime.getTheater().getName()),
            "screenId", showtime.getScreen() == null ? null : showtime.getScreen().getId(),
            "screenName", showtime.getScreen() == null ? "" : value(showtime.getScreen().getName()),
            "screenType", showtime.getScreen() == null ? "" : value(showtime.getScreen().getType()),
            "date", date(showtime.getDate()),
            "time", time(showtime.getTime()),
            "format", value(showtime.getFormat()),
            "language", value(showtime.getLanguage()),
            "price", decimal(showtime.getPrice()),
            "availableSeats", number(showtime.getAvailableSeats()),
            "totalSeats", number(showtime.getTotalSeats()),
            "status", showtimeStatus(showtime.getStatus()),
            "createdAt", instant(showtime.getCreatedAt())
        );
    }

    static Map<String, Object> seat(SeatView seat) {
        return Map.of(
            "id", seat.id(),
            "row", seat.row(),
            "number", seat.number(),
            "type", seat.type(),
            "status", seat.status(),
            "price", decimal(seat.price())
        );
    }

    static Map<String, Object> booking(Booking booking) {
        Showtime showtime = booking.getShowtime();
        return map(
            "id", booking.getId(),
            "userId", booking.getUser() == null ? null : booking.getUser().getId(),
            "showtimeId", showtime == null ? null : showtime.getId(),
            "seatIds", booking.getSeatIds() == null ? List.of() : booking.getSeatIds(),
            "seats", booking.getSeatIds() == null ? List.of() : booking.getSeatIds(),
            "totalPrice", decimal(booking.getTotalPrice()),
            "paymentMethod", value(booking.getPaymentMethod()),
            "bookingStatus", bookingStatus(booking.getBookingStatus()),
            "paymentStatus", paymentStatus(booking.getPaymentStatus()),
            "bookingDate", dateTime(booking.getBookingDate()),
            "bookingCode", value(booking.getBookingCode()),
            "expiryTime", dateTime(booking.getExpiryTime()),
            "isUsed", booking.isUsed(),
            "movieTitle", showtime == null || showtime.getMovie() == null ? "" : value(showtime.getMovie().getTitle()),
            "theaterName", showtime == null || showtime.getTheater() == null ? "" : value(showtime.getTheater().getName()),
            "screenName", showtime == null || showtime.getScreen() == null ? "" : value(showtime.getScreen().getName()),
            "showDate", showtime == null ? "" : date(showtime.getDate()),
            "showTime", showtime == null ? "" : time(showtime.getTime()),
            "createdAt", instant(booking.getCreatedAt()),
            "updatedAt", instant(booking.getUpdatedAt())
        );
    }

    static Map<String, Object> payment(Payment payment) {
        return map(
            "id", payment.getId(),
            "bookingId", payment.getBooking() == null ? null : payment.getBooking().getId(),
            "userId", payment.getBooking() == null || payment.getBooking().getUser() == null ? null : payment.getBooking().getUser().getId(),
            "method", value(payment.getPaymentMethod()),
            "paymentMethod", value(payment.getPaymentMethod()),
            "amount", decimal(payment.getAmount()),
            "status", paymentStatus(payment.getPaymentStatus()),
            "paymentStatus", paymentStatus(payment.getPaymentStatus()),
            "transactionId", value(payment.getTransactionId()),
            "paymentDate", dateTime(payment.getPaymentDate()),
            "createdAt", instant(payment.getCreatedAt())
        );
    }

    static Map<String, Object> news(News news) {
        return map(
            "id", news.getId(),
            "title", value(news.getTitle()),
            "slug", value(news.getSlug()),
            "summary", value(news.getSummary()),
            "content", value(news.getContent()),
            "image", value(news.getImageUrl()),
            "imageUrl", value(news.getImageUrl()),
            "category", value(news.getCategory()),
            "publishDate", dateTime(news.getPublishDate()),
            "author", value(news.getAuthor()),
            "views", number(news.getViews())
        );
    }

    static Map<String, Object> promotion(Promotion promotion) {
        return map(
            "id", promotion.getId(),
            "title", value(promotion.getTitle()),
            "description", value(promotion.getDescription()),
            "discount", decimal(promotion.getDiscount()),
            "discountType", value(promotion.getDiscountType()),
            "validFrom", dateTime(promotion.getValidFrom()),
            "validTo", dateTime(promotion.getValidTo()),
            "image", value(promotion.getImageUrl()),
            "imageUrl", value(promotion.getImageUrl()),
            "terms", value(promotion.getTerms()),
            "status", value(promotion.getStatus())
        );
    }

    static Map<String, Object> banner(Banner banner) {
        return map(
            "id", banner.getId(),
            "type", value(banner.getType()),
            "title", value(banner.getTitle()),
            "image", value(banner.getDisplayImageUrl()),
            "imageUrl", value(banner.getDisplayImageUrl()),
            "link", value(banner.getLink()),
            "movieId", banner.getMovie() == null ? null : banner.getMovie().getId(),
            "order", number(banner.getDisplayOrder()),
            "displayOrder", number(banner.getDisplayOrder()),
            "status", value(banner.getStatus()),
            "createdAt", instant(banner.getCreatedAt())
        );
    }

    static Map<String, Object> user(AppUser user) {
        return map(
            "id", user.getId(),
            "email", value(user.getEmail()),
            "fullName", value(user.getFullName()),
            "firstName", firstName(user.getFullName()),
            "lastName", lastName(user.getFullName()),
            "phone", value(user.getPhone()),
            "dateOfBirth", date(user.getDateOfBirth()),
            "gender", value(user.getGender()),
            "role", userRole(user.getRole()),
            "membershipLevel", value(user.getMembershipLevel()),
            "points", number(user.getPoints()),
            "avatar", value(user.getAvatarUrl()),
            "avatarUrl", value(user.getAvatarUrl()),
            "status", userStatus(user.getStatus()),
            "createdAt", instant(user.getCreatedAt()),
            "updatedAt", instant(user.getUpdatedAt())
        );
    }

    static String bookingStatus(BookingStatus status) {
        return switch (status == null ? BookingStatus.PENDING : status) {
            case PAID -> "confirmed";
            case CANCELLED -> "cancelled";
            case FAILED -> "expired";
            case PENDING -> "pending";
        };
    }

    static String paymentStatus(PaymentStatus status) {
        return switch (status == null ? PaymentStatus.PENDING : status) {
            case SUCCESS -> "completed";
            case FAILED -> "failed";
            case REFUNDED -> "refunded";
            case CANCELLED -> "failed";
            case PENDING -> "pending";
        };
    }

    static String showtimeStatus(ShowtimeStatus status) {
        return switch (status == null ? ShowtimeStatus.UPCOMING : status) {
            case SOLD_OUT -> "sold-out";
            case CANCELLED, ENDED -> "inactive";
            case UPCOMING, NOW_SHOWING -> "active";
        };
    }

    static String seatStatus(SeatStatus status) {
        return status == null ? "available" : status.name().toLowerCase();
    }

    private static String userRole(String role) {
        if (role == null) {
            return "user";
        }
        return role.replace("ROLE_", "").toLowerCase();
    }

    private static String userStatus(String status) {
        if (status == null) {
            return "active";
        }
        return switch (status.toUpperCase()) {
            case "LOCKED" -> "blocked";
            case "INACTIVE", "DISABLED" -> "inactive";
            default -> "active";
        };
    }

    private static String firstName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "";
        }
        String[] parts = fullName.trim().split("\\s+");
        return parts[0];
    }

    private static String lastName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "";
        }
        String[] parts = fullName.trim().split("\\s+", 2);
        return parts.length > 1 ? parts[1] : "";
    }

    private static String value(String value) {
        return value == null ? "" : value;
    }

    private static Map<String, Object> map(Object... values) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (int i = 0; i < values.length; i += 2) {
            result.put((String) values[i], values[i + 1]);
        }
        return result;
    }

    private static int number(Integer value) {
        return value == null ? 0 : value;
    }

    private static Number decimal(BigDecimal value) {
        return value == null ? 0 : value;
    }

    private static String date(LocalDate value) {
        return value == null ? "" : value.toString();
    }

    private static String time(LocalTime value) {
        return value == null ? "" : value.toString();
    }

    private static String dateTime(LocalDateTime value) {
        return value == null ? "" : value.toString();
    }

    private static String instant(Instant value) {
        return value == null ? "" : value.toString();
    }
}
