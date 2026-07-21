package com.cinemabooking.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class MovieForm {
    private Long id;

    @NotBlank(message = "Vui lòng nhập tên phim")
    @Size(max = 255, message = "Tên phim không được vượt quá 255 ký tự")
    private String title;

    @Size(max = 255, message = "Tên tiếng Anh không được vượt quá 255 ký tự")
    private String englishTitle;

    @NotBlank(message = "Vui lòng nhập mô tả")
    @Size(max = 4000, message = "Mô tả không được vượt quá 4000 ký tự")
    private String description;

    @NotBlank(message = "Vui lòng nhập đạo diễn")
    @Size(max = 255, message = "Tên đạo diễn không được vượt quá 255 ký tự")
    private String director;

    @Size(max = 1000, message = "Danh sách diễn viên không được vượt quá 1000 ký tự")
    private String castText;

    @NotEmpty(message = "Vui lòng chọn thể loại")
    private List<Long> genreIds = new ArrayList<>();

    @Min(value = 1, message = "Thời lượng phải lớn hơn 0")
    private Integer duration;

    @NotNull(message = "Vui lòng chọn ngày phát hành")
    private LocalDate releaseDate;

    @NotBlank(message = "Vui lòng chọn đánh giá độ tuổi")
    private String rating;

    @NotBlank(message = "Vui lòng nhập ngôn ngữ")
    private String language;

    @Size(max = 1000, message = "URL poster không được vượt quá 1000 ký tự")
    private String posterUrl;

    private MultipartFile posterFile;

    @Size(max = 1000, message = "URL banner không được vượt quá 1000 ký tự")
    private String bannerUrl;

    private MultipartFile bannerFile;

    @Size(max = 1000, message = "URL logo không được vượt quá 1000 ký tự")
    private String logoUrl;

    private MultipartFile logoFile;

    @Size(max = 1000, message = "URL trailer không được vượt quá 1000 ký tự")
    private String trailerUrl;

    @Pattern(regexp = "^(now-showing|coming-soon|ended)$", message = "Trạng thái phim không hợp lệ")
    private String status = "coming-soon";

    @AssertTrue(message = "Vui lòng tải ảnh poster")
    public boolean isPosterValid() {
        return hasText(posterUrl) || (posterFile != null && !posterFile.isEmpty());
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
