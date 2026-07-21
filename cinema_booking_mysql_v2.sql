-- Cinema Booking MySQL Database Backup
-- Converted from Cloudflare D1 (SQLite) format to MySQL format
-- Created: December 23, 2025
DROP DATABASE IF EXISTS cinema_booking;
CREATE DATABASE IF NOT EXISTS cinema_booking;
USE cinema_booking;
SET FOREIGN_KEY_CHECKS=0;
-- Drop existing tables
DROP TABLE IF EXISTS favorites;
DROP TABLE IF EXISTS seat_locks;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS showtimes;
DROP TABLE IF EXISTS screens;
DROP TABLE IF EXISTS ratings;
DROP TABLE IF EXISTS festivals;
DROP TABLE IF EXISTS ticket_prices;
DROP TABLE IF EXISTS d1_migrations;
DROP TABLE IF EXISTS news;
DROP TABLE IF EXISTS promotions;
DROP TABLE IF EXISTS banners;
DROP TABLE IF EXISTS movies;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS user_tokens;
DROP TABLE IF EXISTS genres;

-- ==================== GENRES TABLE ====================
CREATE TABLE genres (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    slug VARCHAR(255) UNIQUE NOT NULL,
    description TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO genres (id, name, slug, description, created_at) VALUES
(1, 'Drama', 'drama', 'Phim tâm lý, kịch tính', '2025-12-10 12:34:05'),
(2, 'Comedy', 'comedy', 'Phim hài', '2025-12-10 12:34:05'),
(3, 'Family', 'family', 'Phim gia đình', '2025-12-10 12:34:05'),
(4, 'Action', 'action', 'Phim hành động, kịch tính.', '2025-12-10 12:34:05'),
(5, 'Sci-Fi', 'sci-fi', 'Phim khoa học viễn tưởng', '2025-12-10 12:34:05'),
(6, 'Thriller', 'thriller', 'Phim ly kỳ, căng thẳng', '2025-12-10 12:34:05'),
(7, 'Horror', 'horror', 'Phim kinh dị', '2025-12-10 12:34:05'),
(8, 'Romance', 'romance', 'Phim tình cảm', '2025-12-10 12:34:05'),
(9, 'Adventure', 'adventure', 'Phim phiêu lưu', '2025-12-10 12:34:05'),
(10, 'Animation', 'animation', 'Phim hoạt hình', '2025-12-10 12:34:05'),
(11, 'Musical', 'musical', 'Musical and dance movies', '2025-12-10 16:35:36'),
(12, 'Fantasy', 'fantasy', 'Phim phép thuật', '2025-12-12 12:34:05'),
(13, 'Anime', 'anime', 'Phim hoạt hình Nhật Bản', '2025-12-10 12:34:05'),
(14, 'Hành Động', 'hanh-dong', 'Phim hành động kịch tính', '2025-12-13 10:19:49'),
(15, 'Hài Hước', 'hai-huoc', 'Phim hài vui nhộn', '2025-12-13 10:19:49'),
(16, 'Kinh Dị', 'kinh-di', 'Phim kinh dị gay cấn', '2025-12-13 10:19:49'),
(17, 'Tình Cảm', 'tinh-cam', 'Phim tình cảm lãng mạn', '2025-12-13 10:19:49'),
(18, 'Khoa Học Viễn Tưởng', 'khoa-hoc-vien-tuong', 'Phim sci-fi', '2025-12-13 10:19:49'),
(19, 'Phiêu Lưu', 'phieu-luu', 'Phim phiêu lưu mạo hiểm', '2025-12-13 10:19:49'),
(20, 'Tâm Lý', 'tam-ly', 'Phim tâm lý sâu sắc', '2025-12-13 10:19:49'),
(21, 'Hoạt Hình', 'hoat-hinh', 'Phim hoạt hình animation', '2025-12-13 10:19:49'),
(22, 'Gia Đình', 'gia-dinh', 'Phim dành cho gia đình', '2025-12-13 10:19:49'),
(23, 'Lịch Sử', 'lich-su', 'Phim lịch sử', '2025-12-13 10:19:49');

-- ==================== MOVIES TABLE ====================
CREATE TABLE movies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    english_title VARCHAR(255),
    description TEXT,
    director VARCHAR(500),
    cast TEXT,
    genre_ids TEXT,
    duration INT,
    release_date DATE,
    rating DOUBLE,
    language VARCHAR(100),
    poster_url TEXT,
    banner_url TEXT,
    trailer_url TEXT,
    status VARCHAR(50) DEFAULT 'NOW_SHOWING',
    views INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    logo_url TEXT,
    screening_format VARCHAR(50) DEFAULT '2D',
    age_rating VARCHAR(50) DEFAULT 'P',
    country VARCHAR(100) DEFAULT 'Việt Nam',
    base_price DECIMAL(10, 2) DEFAULT 70000.00,
    KEY idx_movies_status (status),
    KEY idx_movies_release_date (release_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO movies (id, title, english_title, description, director, cast, genre_ids, duration, release_date, rating, language, poster_url, banner_url, trailer_url, status, views, created_at, updated_at, logo_url, screening_format, age_rating, country, base_price) VALUES
(1, 'Tiểu yêu quái núi lãng lãng', 'Lang Lang Mountain Nobody', 'Bộ phim xoay quanh hành trình kỳ quái của bốn tiểu yêu thuộc tầng lớp thấp kém', 'Shui Yu, Han Dongqing', 'Chen Ziping, Lu Yang, Dong Wenliang, Cong Liu, Lin Qiang, Zhang Wentian, Meng Li, Chen Zhe', '2, 5,10', 118, '2025-01-17', '7.8', 'Vietnamese Dubbed', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/77b34d14a5f581d616c958962824e868.png', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/d866207ebfaa9922ade2dd77a2951171.jpg', 'https://youtu.be/7fKZJxQs11A', 'NOW_SHOWING', 625, '2025-12-11 16:45:37', '2025-12-11 16:45:37', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/8e42637531a01e3dff650803b871e9fb.png', '2D', 'P', 'Trung Quốc', 70000.00),
(2, 'Anh Trai Say Xe', 'The First Ride', 'Sau 24 năm \"nói miệng\" mà chưa bao giờ làm được, bốn người bạn chí cốt Tae Jung, Do Jin, Yeon Min và Geum Bok cuối cùng cũng thực hiện ước mơ lớn nhất đời mình: một chuyến du lịch nước ngoài đầu tiên cùng nhau. Nhưng đời không như mơ, ngay ngày khởi hành, một \"vị khách bí ẩn\" tên Ok Shim bất ngờ nhập hội, kéo cả nhóm vào chuỗi tình huống dở khóc dở cười khiến chuyến đi trở thành… ký ức có 1-0-2.', 'Nam Dae-joong', 'Kang Ha-neul, Kim Young-kwang, Cha Eun-woo, Kang Yeong-seok, Han Seon-hwa', '1,8,9', 118, '2025-01-10', '6.9', 'Vietnamese Dubbed', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/e575d3956eda97c38b4319f22be7a4f9.png', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/0aafcdfdae29b49ad4c0505c4dc6b644.jpg', 'https://youtu.be/uB94gXmcxR4?si=XEtzm8Xdi0R7d-a7', 'NOW_SHOWING', 3242, '2025-12-12 16:45:37', '2025-12-12 00:31:07', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/e03c207729f0866575bcb38076e5c45b.png', '2D', 'P', 'Việt Nam', 70000.00),
(3, 'Wicked: Phần 2', 'Wicked: For Good', 'Chương cuối của câu chuyện bắt đầu khi Elphaba và Glinda đã xa cách, mỗi người đang sống với hậu quả từ những lựa chọn của riêng mình. Elphaba giờ đây bị cả xứ Oz xem như Phù thủy độc ác phương Tây, trong khi đó Glinda đã trở thành biểu tượng quyến rũ của Lòng tốt đối với toàn bộ xứ Oz. Và mọi thứ thay đổi khi một cô gái đến từ Kansas bất ngờ xuất hiện, khiến cuộc sống của xứ Oz bị đảo lộn. Glinda và Elphaba buộc phải cùng nhau đối mặt lần cuối, họ phải thật sự thấu hiểu nhau, bằng sự trung thực và đồng cảm, nếu muốn thay đổi chính mình và cả vận mệnh của xứ Oz. Liệu Elphaba và Glinda có thể vượt qua số phận đã được định sẵn để viết lại tương lai cho xứ sở phép màu này?', 'Jon M. Chu, Jack Ravenscroft, Joey Coughlin, Joe Barlow', 'Cynthia Erivo, Ariana Grande, Jeff Goldblum, Michelle Yeoh, Jonathan Bailey, Ethan Slater, Colman Domingo', '12, 9, 5', 137, '2025-01-12', '7.0', 'Vietnamese Dubbed', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/2a1d5807f841cf43607764f5fcf1cb2a.png', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/6a2c58644e5ce38d5f87684e923c18f0.png', 'https://youtu.be/lZ4_nMbdlFQ?si=KmepQOJ4eoKj34bG', 'NOW_SHOWING', 45167, '2025-12-12 16:45:37', '2025-12-12 00:31:07', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/b7fd897464cd8c3f063447b7e48a041f%20(1).png', '2D', 'P', 'Mỹ', 70000.00),
(4, 'Chainsaw Man - The Movie: Chương Reze', 'Chainsaw Man - The Movie: Reze Arc', 'Tiếp nối series anime chuyển thể đình đám, Chainsaw Man lần đầu tiên oanh tạc màn ảnh rộng trong một cuộc phiêu lưu hoành tráng, ngập tràn các phân cảnh hành động. Ở phần trước, ta đã biết Denji từng làm Thợ Săn Quỷ cho yakuza để trả món nợ của cha mẹ nhưng bị họ phản bội và trừ khử. Trong khoảnh khắc hấp hối, chú chó quỷ cưa máy Pochita (người bạn đồng hành trung thành của Denji) đã đưa ra một khế ước, cứu sống cậu và hợp thể cùng cậu. Từ đó, một Quỷ Cưa bất khả chiến bại ra đời. Giờ đây ở Chainsaw Man – The Movie: Chương Reze, trong cuộc chiến tàn khốc giữa quỷ dữ, thợ săn quỷ và những kẻ thù trong bóng tối, một cô gái bí ẩn tên Reze xuất hiện trong thế giới của Denji. Denji buộc phải đối mặt với trận chiến sinh tử khốc liệt nhất của mình, một trận chiến được tiếp sức bởi tình yêu trong một thế giới nơi mọi người phải sinh tồn mà không biết bất kỳ luật lệ nào.', 'Sota Shigetsugu, Masato Nakazono, Tatsuya Yoshihara', 'Kikunosuke Toya', '10, 13, 5, 8', 100, '2025-01-17', '8.4', 'Vietnamese Dubbed', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/b6d8369187549b362c408e5aa7be7734.png', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/eb306939fa7568010872341d862118f1.jpg', 'https://youtu.be/9JTsXUMA6eg?si=qXx0zyknTYYAskq-', 'NOW_SHOWING', 4813, '2025-12-11 16:45:37', '2025-12-11 16:45:37', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/0cc46dae414795c7c659d82dd7654823.png', '2D', 'P', 'Nhật Bản', 70000.00),
(5, 'Thị Trưởng Kingstown', 'Mayor of Kingstown', 'Tại một thị trấn nhỏ ở Michigan, nơi kinh doanh nhà tù là ngành phát đạt duy nhất, gia đình McClusky là những người môi giới quyền lực giữa cảnh sát, tội phạm, tù nhân, cai ngục và chính trị gia trong một thành phố hoàn toàn phụ thuộc vào nhà tù và những tù nhân mà họ giam giữ.', 'Taylor Sheridan, Hugh Dillon', 'Jeremy Renner, Hugh Dillon, Tobi Bamtefa, Taylor Handley, Emma Laird, Derek Webster, Hamish Allan-Headley, Nishi Munshi', '4, 6', 120, '2025-01-17', '8.4', 'Vietnamese Dubbed', 'https://static.nutscdn.com/vimg/300-0/316e4b9b9a31947f7d1da2663283ec32.jpg', 'https://static.nutscdn.com/vimg/1920-0/3a69d9923a9b9c8f005a562662fab2db.webp', 'https://youtu.be/VkQzvwxOp0s?si=7L-LM6TJqXjF5Od1', 'NOW_SHOWING', 555, '2025-12-11 16:45:37', '2025-12-11 16:45:37', 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQLNPuaPCWIOit_XLrYilDDkFXRFAQjBU5C1Q&s', '2D', 'P', 'Mỹ', 70000.00),
(6, 'Nòng Súng: Hang Ổ của Sói', 'Muzzle: City of Wolves', 'Jake Rosser sống yên ổn cùng gia đình và chú chó nghiệp vụ đã nghỉ hưu. Khi một băng nhóm tấn công họ, anh hợp tác với Argos, đối tác K-9 mới, để truy đuổi bọn tội phạm và bảo vệ gia đình.', 'John Stalberg Jr', 'Aaron Eckhart, Tanya van Graan, Karl Thaning, Dean Goldblum, Dominique Maher, Grant Ross, Adrian Collins, Jessica Stanley', '4, 6, 9', 93, '2025-01-17', '5.2', 'Vietnamese Dubbed', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/d0e526e09711fa9095115b4759bff515.webp', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/35fdc898dbafe4b29879cdda0437913f.png', 'https://www.youtube.com/watch?v=pmwhUan8QL8', 'NOW_SHOWING', 4535, '2025-12-11 16:45:37', '2025-12-11 16:45:37', NULL, '2D', 'P', 'Hàn Quốc', 70000.00),
(7, 'Jay Kelly', 'Jay Kelly', 'Trong bộ phim đến từ ứng viên giải Oscar Noah Baumbach, ngôi sao điện ảnh Jay Kelly đối mặt với quá khứ và hiện tại trên hành trình đi khắp châu Âu cùng người quản lý tận tụy.', 'Noah Baumbach, Andy Madden', 'George Clooney, Adam Sandler, Laura Dern, Billy Crudup, Greta Gerwig, Jim Broadbent, Patrick Wilson, Riley Keough', '2, 3, 9', 133, '2025-01-17', '7.8', 'Vietnamese Dubbed', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/36bef889782da97e1c874cf21bf356e3.png', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/85c7ec6ffa7c79f256d8ab49911d6006.png', 'https://www.youtube.com/watch?v=I8GbcVkqZwQ', 'COMING_SOON', 4534, '2025-12-11 16:45:37', '2025-12-18 08:12:47', NULL, '2D', 'P', 'Mỹ', 70000.00),
(8, 'Kỳ An Nghỉ', 'Keeper', 'Liz và Malcolm quyết định kỷ niệm ngày đặc biệt của họ tại căn cabin hẻo lánh giữa rừng sâu, nơi thuộc về Malcolm. Khung cảnh yên tĩnh ban đầu mang lại cảm giác bình yên và lãng mạn, cho đến khi Malcolm nhận cuộc gọi khẩn và buộc phải quay lại thành phố, để Liz ở lại một mình. Khi màn đêm buông xuống, những âm thanh kỳ lạ vang lên từ trong bóng tối, và Liz cảm nhận có một thứ gì đó đang dõi theo mình. Một thực thể tà ác dần lộ diện, kéo cô vào chuỗi bí mật kinh hoàng bị chôn vùi trong lịch sử của căn cabin. Ranh giới giữa thực và ảo trở nên mờ nhạt, và Liz phải chiến đấu để sống sót, cũng như khám phá lời nguyền ám ảnh nơi này suốt bao năm qua.', 'Jason Yeung, Bria Rose Wilk, Osgood Perkins, Adam McCarthy', 'Tatiana Maslany, Rossif Sutherland, Birkett Turton, Eden Weiss, Cassandra Ebner, Tess Degenstein, Erin Boyes, Gina Vultaggio', '6, 7, 16', 96, '2025-01-17', '6.3', 'Vietnamese Dubbed', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/002654791b3a0054fd5f8c4e66def3df.png', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/67aac592636c914943252ce89bdf599b.png', 'https://www.youtube.com/watch?v=smt9j8-xXGk', 'COMING_SOON', 4645, '2025-12-11 16:45:37', '2025-12-18 08:08:41', NULL, '2D', 'P', 'Hàn Quốc', 70000.00),
(10, 'Giấc Mơ Xe Lửa', 'Train Dreams', 'Một phu đốn gỗ có cuộc đời thanh tao và bình dị khi anh trải qua tình yêu và mất mát trong thời đại có nhiều thay đổi to lớn ở nước Mỹ đầu thế kỷ 20.', 'Cédric Chabloz, Clint Bentley, Cameron H. Price', 'Joel Edgerton, Felicity Jones, Kerry Condon, Paul Schneider Clifton Collins, Jr. Will Patton, Alfred Hsing, John Diehl', '3, 20', 100, '2025-01-17', '5.0', 'Vietnamese Dubbed', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/5cdb1c41b1d14c375f1fd5b42601e0f3.png', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/500271c736618dd3c06ea18770c72894.png', 'https://www.youtube.com/watch?v=sj4v0hpCQ80', 'COMING_SOON', 7886, '2025-12-11 16:45:37', '2025-12-18 08:08:35', NULL, '2D', 'P', 'Việt Nam', 70000.00),
(11, 'Mặt Trời Treo Giữa Bầu Trời', 'The Sun Rises on Us All', 'Mặt Trời Treo Giữa Bầu Trời kể về cuộc tái ngộ sau bảy năm xa cách giữa Mỹ Vân (Tân Chỉ Lôi) và mối tình đầu Bảo Thụ (Trương Tụng Văn). Lần gặp gỡ này diễn ra trong bối cảnh éo le: Mỹ Vân đang mang thai, còn Bảo Thụ vừa mãn hạn tù và mang trong mình căn bệnh ung thư. Từ đó, phim khơi dậy những xung đột, khát vọng tha thứ và sự mong manh của tình yêu. Ngoài ra, tác phẩm cũng phác họa bức tranh đô thị Trung Quốc đương đại, nơi con người dễ trở nên lạc lõng giữa đám đông hối hả, còn những mối quan hệ tưởng chừng bền chặt cũng có thể tan vỡ và để lại khoảng trống khó lấp đầy.', 'Cai Shangjun', 'Xin Zhilei, Zhang Songwen, William Feng, Xue Yuanyuan, Qiao Linkai, Yi Xinyun, Ye Peishi, Shan Baozhong', '8, 17, 20', 95, '2025-01-17', '9.2', 'Vietnamese Dubbed', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/6ad99f91f2d13bd45ba5bf355470cf65.png', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/3ff3c5c1b437feb24e474fddc33e9d55.png', 'https://www.youtube.com/watch?v=7xDjGeF-sCQ', 'COMING_SOON', 1235, '2025-12-11 16:45:37', '2025-12-18 08:08:26', NULL, '2D', 'P', 'Việt Nam', 70000.00),
(12, 'Cuộc Phiêu Lưu Trong Giấc Mộng', 'In Your Dreams', 'Bộ đôi chị gái và em trai nọ phiêu lưu khắp vùng đất siêu quái đản trong mơ để thỉnh cầu Người Cát ban cho họ một gia đình hoàn hảo.', 'Erik Benson, Alex Woo', 'Jolie Hoang-Rappaport, Elias Janssen, Simu Liu, Craig Robinson, Cristin Milioti, Gia Carides, Omid Djalili, SungWon Cho', '2, 3, 5, 9', 123, '2025-01-17', '8.1', 'Vietnamese Dubbed', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/movies/1765962389415-cvadds.png', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/b099624e61dae8b8f25c3d29016cbb16.png', 'https://www.youtube.com/watch?v=P1adPp82q1k', 'ENDED', 77578, '2025-12-11 16:45:37', '2025-12-19 08:10:00', NULL, '2D', 'P', 'Việt Nam', 70000.00),
(16, 'Kẻ Đâm Lén: Đánh Thức Người Chết', 'Wake Up Dead Man: A Knives Out Mystery', 'Thám tử Benoit Blanc bắt tay với vị linh mục trẻ nhiệt huyết để điều tra một tội ác hoàn toàn bất khả thi tại nhà thờ ở thị trấn nhỏ có quá khứ đen tối.', 'Rian Johnson, Matthew Sharp, Nicholas White', 'Daniel Craig, Josh O\'Connor, Glenn Close, Josh Brolin, Mila Kunis, Jeremy Renner, Kerry Washington, Andrew Scott', '15, 19, 6', 145, '2025-12-17', NULL, 'Vietnamese Dubbed', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/movies/1765940835240-u8js3b.png', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/movies/1765940826988-badbp9.png', 'https://youtu.be/eHM1K1JByBI?si=7ESyz5Unvz5giNDJ', 'NOW_SHOWING', 0, '2025-12-17 02:36:32', '2025-12-17 03:07:25', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/movies/1765939426140-t7zilf.png', '2D', 'T16', 'Hàn Quốc', 70000.00);
-- ==================== USERS TABLE ====================
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255),
    phone VARCHAR(20),
    date_of_birth DATE,
    gender VARCHAR(50),
    role VARCHAR(50) DEFAULT 'user',
    membership_level VARCHAR(50),
    points INT DEFAULT 0,
    avatar_url TEXT,
    status VARCHAR(50) DEFAULT 'active',
    email_verified TINYINT(1) DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    verification_token VARCHAR(255),
    verification_expiry DATETIME,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    KEY idx_users_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE user_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token VARCHAR(100) NOT NULL UNIQUE,
    otp_code VARCHAR(10),
    token_type VARCHAR(30) NOT NULL,
    expires_at DATETIME NOT NULL,
    used_at DATETIME NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_user_tokens_token (token),
    KEY idx_user_tokens_user_type (user_id, token_type),
    CONSTRAINT fk_user_tokens_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO users (id, email, password, full_name, phone, date_of_birth, gender, role, membership_level, points, avatar_url, status, email_verified, created_at, updated_at, verification_token, verification_expiry, first_name, last_name) VALUES
(1, 'admin@cinema.com', 'admin123', 'Admin User', '0123456789', '1990-01-01', 'male', 'admin', 'platinum', 10000, '', 'active', 1, '2025-12-10 12:55:49', '2025-12-10 12:55:49', NULL, NULL, 'Admin', 'User'),
(2, 'user@cinema.com', 'user123', 'Regular User', '0987654321', '1995-05-15', 'female', 'user', 'gold', 5000, '', 'active', 1, '2025-12-10 12:55:49', '2025-12-10 12:55:49', NULL, NULL, 'Regular', 'User'),
(3, 'test@cinema.com', 'test123', 'Test User', '0369852147', '2000-10-20', 'other', 'user', 'silver', 1000, '', 'active', 1, '2025-12-10 12:55:49', '2025-12-10 12:55:49', NULL, NULL, 'Test', 'User'),
(4, 'admin@cinema.vn', 'admin123', 'Quản Trị Viên', '0901234567', '1990-01-15', NULL, 'admin', NULL, 0, NULL, 'active', 1, '2025-12-13 10:19:06', '2025-12-13 10:19:06', NULL, NULL, 'Quản', 'Trị Viên'),
(6, 'test@example.com', 'test123', 'Trần Thị B', '0923456789', '1998-08-10', NULL, 'user', NULL, 0, NULL, 'active', 1, '2025-12-13 10:19:06', '2025-12-13 10:19:06', NULL, NULL, 'Trần', 'Thị B'),
(7, 'john.doe@gmail.com', 'john123', 'John Doe', '0934567890', '1992-03-25', NULL, 'user', NULL, 0, NULL, 'active', 1, '2025-12-13 10:19:06', '2025-12-13 10:19:06', NULL, NULL, 'John', 'Doe'),
(36, 'khanhanke@gmail.com', 'user123', 'Đặng An', '0975810928', '2025-12-12', 'male', 'user', 'bronze', 0, NULL, 'active', 1, '2025-12-15 03:09:58', '2025-12-15 03:09:58', NULL, NULL, 'Đặng', 'An'),
(37, 'ambivertans@gmail.com', 'user123', 'Đặng An', '0975810928', '2025-12-11', 'male', 'user', 'bronze', 0, NULL, 'active', 0, '2025-12-15 03:11:39', '2025-12-15 03:11:39', '286601cb-c2d6-408b-86e8-e47b244a7e12', '2025-12-16 03:11:39', 'Đặng', 'An'),
(40, 'sivanh740@gmail.com', '123456', NULL, '0354978826', '2000-12-18', 'male', 'user', 'bronze', 0, NULL, 'active', 1, '2025-12-18 18:55:53', '2025-12-23 10:27:01', NULL, NULL, 'alu', 'Si'),
(41, 'hihi@gmail.com', '123123', NULL, '0129983761', '2000-12-04', 'male', 'user', 'bronze', 0, NULL, 'active', 0, '2025-12-22 07:40:23', '2025-12-22 07:40:23', '2a10d13b-703b-4aa9-822b-e2c86e31fce1', '2025-12-23 07:40:23', 'hịiji', 'hihi'),
(42, 'sivanh@gmail.com', '123456', NULL, '0456657575', '2025-12-19', 'male', 'user', 'bronze', 0, NULL, 'active', 0, '2025-12-23 03:25:28', '2025-12-23 03:25:28', 'be9fc6f1-743d-45c1-8897-3bc2a9fc9d31', '2025-12-24 03:25:28', 'Việt Anh', 'Đoàn'),
(43, 'khanhanke+1@gmail.com', 'user123', NULL, '0975784674', '2025-12-03', 'male', 'user', 'bronze', 0, NULL, 'active', 1, '2025-12-23 06:34:05', '2025-12-23 06:34:05', NULL, NULL, 'Đặng', 'An'),
(44, 'hihi123@gmail.com', '123456789', NULL, '0123456789', '2020-05-22', 'other', 'user', 'bronze', 0, NULL, 'active', 0, '2026-04-29 21:26:43', '2026-04-29 21:26:43', '9d9604d1-e172-4b64-956d-01be35062da5', '2026-04-30 21:26:43', 'hihii', 'hihhi');

-- ==================== BANNERS TABLE ====================
CREATE TABLE banners (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    type VARCHAR(50) NOT NULL,
    title VARCHAR(255),
    image_url TEXT,
    link TEXT,
    movie_id BIGINT,
    display_order INT DEFAULT 0,
    status VARCHAR(50) DEFAULT 'active',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NULL,
    FOREIGN KEY (movie_id) REFERENCES movies(id) ON DELETE SET NULL,
    KEY idx_banners_status (status, display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO banners (id, type, title, image_url, link, movie_id, display_order, status, created_at, updated_at) VALUES
(2, 'movie', 'Anh Trai Say Xe', NULL, NULL, 2, 4, 'active', '2025-12-12 16:46:04', '2025-12-23 06:06:21'),
(3, 'movie', 'Wicked: Phần 2', NULL, NULL, 3, 5, 'active', '2025-12-12 00:45:31', '2025-12-23 06:06:21'),
(4, 'movie', 'Chainsaw Man - The Movie: Reze Arc', NULL, NULL, 4, 7, 'active', '2025-12-11 16:46:04', '2025-12-23 06:21:26'),
(5, 'event', 'Updated Title', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/banners/1765931976048-567drz.jpg', NULL, NULL, 3, 'active', '2025-12-17 00:18:12', '2025-12-23 06:06:21'),
(348814484, 'movie', NULL, NULL, NULL, 6, 8, 'active', '2025-12-23 05:56:59', '2025-12-23 06:21:26'),
(891870862, 'movie', NULL, NULL, NULL, 1, 6, 'active', '2025-12-23 06:21:26', NULL);

-- ==================== PROMOTIONS TABLE ====================
CREATE TABLE promotions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    discount DECIMAL(10, 2),
    discount_type VARCHAR(50),
    valid_from DATETIME,
    valid_to DATETIME,
    image_url TEXT,
    terms TEXT,
    status VARCHAR(50) DEFAULT 'active',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NULL,
    content LONGTEXT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO promotions (id, title, description, discount, discount_type, valid_from, valid_to, image_url, terms, status, created_at, updated_at, content) VALUES
(1, 'Giảm 50% vé thứ 2', 'Áp dụng cho tất cả các suất chiếu vào thứ 2', 50.00, 'percentage', '2025-01-01 00:00:00', '2025-12-31 23:59:59', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/promotions/1765960115321-5vmxyo.png', 'Không áp dụng cho ghế VIP', 'active', '2025-12-10 12:51:17', '2025-12-17 08:28:36', NULL),
(2, 'Combo bắp nước chỉ 99K', 'Combo 2 bắp + 2 nước ngọt', 99000.00, 'fixed', '2025-12-01 00:00:00', '2025-12-31 23:59:59', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/promotions/1765959970271-5dgh9j.png', 'Áp dụng cả tuần', 'active', '2025-12-10 12:51:17', '2025-12-17 08:26:11', NULL),
(3, 'Thành viên mới giảm 100K', 'Giảm ngay 100K cho lần đầu đăng ký', 100000.00, 'fixed', '2025-01-01 00:00:00', '2025-12-31 23:59:59', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/promotions/1765960239037-v0et2f.png', 'Chỉ áp dụng cho đơn hàng từ 200K', 'active', '2025-12-10 12:51:17', '2025-12-17 08:30:46', NULL),
(4, 'Ưu đãi đặc biệt tháng 8', 'Áp dụng và tháng *', 9000.00, 'percentage', '2025-01-01 00:00:00', '2025-12-31 23:59:59', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/image%20(1).png', 'NULL', 'active', '2025-12-10 12:51:17', '2025-12-17 00:39:13', NULL),
(6, 'GÀ RÁN SIÊU MÊ LY ĐỒNG GIÁ CHỈ 79K CÁC SET GÀ RÁN', 'Thứ 2 - Tuần thứ ba của tháng, các khán giả thân iu sẽ được thưởng thức gà rán mê ly đồng giá chỉ 79k các set gà rán.\nĐến rạp xem phim và thưởng thức gà rán siêu mê ly siêu hạt dẻ các bạn nha!', 1.00, 'fixed', '2025-12-17 00:00:00', '2025-12-21 23:59:59', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/promotions/1765965874905-tyrvy1.png', NULL, 'active', '2025-12-17 08:37:21', '2025-12-17 10:04:35', '<p class=\"ql-align-justify ql-indent-2\"><img src=\"http://apiv2.chieuphimquocgia.com.vn/Content/Images/Master/0018381.jpg\"></p><p class=\"ql-align-justify ql-indent-2\"><br></p><p class=\"ql-align-justify ql-indent-2\"><img src=\"http://apiv2.chieuphimquocgia.com.vn/Content/Images/Master/0018382.jpg\"></p><p class=\"ql-align-justify ql-indent-2\"><br></p><p class=\"ql-indent-1 ql-align-justify\"><img src=\"http://apiv2.chieuphimquocgia.com.vn/Content/Images/Master/0018383.jpg\">﻿<img src=\"http://apiv2.chieuphimquocgia.com.vn/Content/Images/Master/0018384.jpg\"></p><p><br></p>'),
(324207352, 'aa', 'aa', 1.00, 'percentage', '2025-12-23 00:00:00', '2025-12-24 23:59:59', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/promotions/1766463990119-lncoq3.png', NULL, 'inactive', '2025-12-23 04:26:32', NULL, '<p>â</p>'),
(613828348, 'aaa', 'aaa', 0.00, 'percentage', '2025-12-23 00:00:00', '2025-12-24 23:59:59', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/promotions/1766463671896-7lbfsx.jpg', NULL, 'inactive', '2025-12-23 04:21:14', NULL, '<p>aaa</p>'),
(956534979, 'bbbb', 'Thứ 2 - Tuần thứ ba của tháng, các khán giả thân iu sẽ được thưởng thức gà rán mê ly đồng giá chỉ 79k các set gà rán.\nĐến rạp xem phim và thưởng thức gà rán siêu mê ly siêu hạt dẻ các bạn nha!', 0.00, 'fixed', '2025-12-23 00:00:00', '2025-12-24 23:59:59', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/promotions/1766463600726-pnd2vj.png', NULL, 'expired', '2025-12-23 04:20:05', NULL, '<p class=\"ql-indent-2 ql-align-justify\"><img src=\"http://apiv2.chieuphimquocgia.com.vn/Content/Images/Master/0018381.jpg\"></p><p class=\"ql-indent-2 ql-align-justify\"><img src=\"http://apiv2.chieuphimquocgia.com.vn/Content/Images/Master/0018382.jpg\"></p><p><img src=\"http://apiv2.chieuphimquocgia.com.vn/Content/Images/Master/0018383.jpg\">﻿<img src=\"http://apiv2.chieuphimquocgia.com.vn/Content/Images/Master/0018384.jpg\"></p>');

-- ==================== NEWS TABLE ====================
CREATE TABLE news (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    slug VARCHAR(255) UNIQUE NOT NULL,
    summary TEXT,
    content LONGTEXT,
    author VARCHAR(100),
    category VARCHAR(100),
    image_url TEXT,
    publish_date DATETIME,
    status VARCHAR(50) DEFAULT 'draft',
    views INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_news_slug (slug),
    KEY idx_news_status (status, publish_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO news (id, title, slug, summary, content, author, category, image_url, publish_date, status, views, created_at, updated_at) VALUES
(5, 'TRUNG TÂM CHIẾU PHIM QUỐC GIA KÝ KẾT HỢP TÁC CHIẾN LƯỢC, ĐẨY MẠNH HIỆN ĐẠI HÓA VÀ SỨ MỆNH GIÁO DỤC QUA ĐIỆN ẢNH', 'ncc', 'TRUNG TÂM CHIẾU PHIM QUỐC GIA KÝ KẾT HỢP TÁC CHIẾN LƯỢC, ĐẨY MẠNH HIỆN ĐẠI HÓA VÀ SỨ MỆNH GIÁO DỤC QUA ĐIỆN ẢNH', '<p class=\"ql-align-justify\">TRUNG TÂM CHIẾU PHIM QUỐC GIA KÝ KẾT HỢP TÁC CHIẾN LƯỢC, ĐẨY MẠNH HIỆN ĐẠI HÓA VÀ SỨ MỆNH GIÁO DỤC QUA ĐIỆN ẢNH</p>', 'Admin 1', 'events', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/news/1765993384528-intkfv.png', '2025-12-18 00:00:00', 'published', 0, '2025-12-17 17:08:51', '2025-12-17 17:43:04');

-- ==================== RATINGS TABLE ====================
CREATE TABLE ratings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    movie_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    user_name VARCHAR(255),
    age_rating VARCHAR(50),
    comment TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (movie_id) REFERENCES movies(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY unique_rating (movie_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== SCREENS TABLE ====================
CREATE TABLE screens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    screen_type VARCHAR(100),
    total_seats INT,
    seat_layout LONGTEXT,
    status VARCHAR(50) DEFAULT 'active',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO screens (id, name, screen_type, total_seats, seat_layout, status, created_at, updated_at) VALUES
(3, 'Phòng 3', 'Standard', 120, '{\"rows\": 12, \"columns\": 10}', 'active', '2025-12-13 11:41:13', '2025-12-17 03:18:44'),
(4, 'Phòng 4', 'IMAX', 150, '{\"rows\": 15, \"columns\": 10}', 'active', '2025-12-13 11:41:13', '2025-12-13 11:41:13'),
(5, 'Phòng 5', '4DX', 60, '{\"rows\": 6, \"columns\": 10}', 'active', '2025-12-13 11:41:13', '2025-12-13 11:41:13'),
(6, 'Phòng 6', 'Standard', 100, '{\"rows\": 10, \"columns\": 10}', 'active', '2025-12-13 11:41:13', '2025-12-13 11:41:13'),
(127076977, 'phong9', 'Premium', 20, '{\"rows\":[{\"row\":\"A\",\"seats\":[{\"number\":1,\"type\":\"standard\",\"available\":true}]}]}', 'active', '2025-12-23 06:38:46', '2025-12-23 06:38:46'),
(454353154, 'phong12', 'Premium', 20, '{\"rows\":[{\"row\":\"A\",\"seats\":[{\"number\":1,\"type\":\"standard\",\"available\":true}]}]}', 'active', '2025-12-23 03:31:55', '2025-12-23 03:31:55');

-- ==================== SHOWTIMES TABLE ====================
CREATE TABLE showtimes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    movie_id BIGINT NOT NULL,
    screen_id BIGINT NOT NULL,
    show_date DATE NOT NULL,
    show_time TIME NOT NULL,
    price DECIMAL(10, 2),
    available_seats INT,
    status VARCHAR(50) DEFAULT 'active',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    pricing VARCHAR(255) DEFAULT '{\"standard\": 1.0, \"vip\": 1.2, \"couple\": 1.3}',
    format VARCHAR(20) DEFAULT '2D',
    FOREIGN KEY (movie_id) REFERENCES movies(id) ON DELETE CASCADE,
    FOREIGN KEY (screen_id) REFERENCES screens(id) ON DELETE CASCADE,
    KEY idx_showtimes_screen (screen_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO showtimes (id, movie_id, screen_id, show_date, show_time, price, available_seats, status, created_at, updated_at, pricing, format) VALUES
(466, 1, 3, '2025-12-17', '10:00:00', 80000.00, 120, 'active', '2025-12-17 10:16:01', '2025-12-17 10:16:01', '{\"standard\": 1.0, \"vip\": 1.2, \"couple\": 1.3}', '2D'),
(467, 1, 3, '2025-12-17', '14:30:00', 80000.00, 120, 'active', '2025-12-17 10:16:01', '2025-12-17 10:16:01', '{\"standard\": 1.0, \"vip\": 1.2, \"couple\": 1.3}', '2D'),
(468, 1, 4, '2025-12-17', '18:10:00', 90000.00, 150, 'active', '2025-12-17 10:16:01', '2025-12-17 10:16:01', '{\"standard\": 1.0, \"vip\": 1.2, \"couple\": 1.3}', '2D'),
(554767600, 4, 3, '2025-12-25', '03:45:00', 80000.00, 118, 'active', '2025-12-23 05:10:59', '2025-12-23 05:10:59', '{\"standard\": 1.0, \"vip\": 1.2, \"couple\": 1.3}', '2D'),
(641857727, 3, 3, '2025-12-23', '01:15:00', 70000000.00, 120, 'active', '2025-12-23 06:56:15', '2025-12-23 06:56:15', '{\"standard\": 1.0, \"vip\": 1.2, \"couple\": 1.3}', '2D'),
(711492274, 2, 3, '2025-12-31', '01:00:00', 110000.00, 120, 'active', '2025-12-23 03:40:00', '2025-12-23 03:40:00', '{\"standard\": 1.0, \"vip\": 1.2, \"couple\": 1.3}', '2D'),
(847493990, 7, 4, '2025-12-21', '03:15:00', 180000.00, 150, 'active', '2025-12-19 00:51:52', '2025-12-19 00:51:52', '{\"standard\": 1.0, \"vip\": 1.2, \"couple\": 1.3}', '2D'),
(933877450, 2, 6, '2025-12-30', '01:30:00', 220000.00, 100, 'active', '2025-12-23 03:37:04', '2025-12-23 03:37:04', '{\"standard\": 1.0, \"vip\": 1.2, \"couple\": 1.3}', '2D');

-- ==================== BOOKINGS TABLE ====================
CREATE TABLE bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    showtime_id BIGINT NOT NULL,
    seats JSON NOT NULL,
    total_price DECIMAL(10, 2) NOT NULL,
    booking_status VARCHAR(50) DEFAULT 'pending',
    payment_status VARCHAR(50) DEFAULT 'pending',
    booking_code VARCHAR(255) UNIQUE,
    qr_code LONGTEXT,
    is_used TINYINT(1) DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (showtime_id) REFERENCES showtimes(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO bookings (id, user_id, showtime_id, seats, total_price, booking_status, payment_status, booking_code, qr_code, is_used, created_at, updated_at) VALUES
(145, 2, 479, JSON_ARRAY('F5'), 102000.00, 'confirmed', 'paid', 'BK1765993686790', 'https://quickchart.io/qr?text=BK1765993686790&size=200', 0, '2025-12-17 17:48:01', '2025-12-17 17:49:13'),
(146, 2, 478, JSON_ARRAY('H5', 'G8'), 201875.00, 'pending', 'pending', 'BK1766051941109', NULL, 0, '2025-12-18 09:58:55', '2025-12-18 09:58:55'),
(147, 2, 502, JSON_ARRAY('D5'), 153900.00, 'pending', 'pending', 'BK1766052007451', NULL, 0, '2025-12-18 10:00:01', '2025-12-18 10:00:01'),
(148, 2, 490, JSON_ARRAY('A6'), 142500.00, 'confirmed', 'paid', 'BK1766052144613', 'https://quickchart.io/qr?text=BK1766052144613&size=200', 0, '2025-12-18 10:02:18', '2025-12-18 10:03:38'),
(149, 36, 486, JSON_ARRAY('A1'), 107100.00, 'confirmed', 'paid', 'BK1766108854761', 'https://quickchart.io/qr?text=BK1766108854761&size=200', 0, '2025-12-19 01:40:19', '2025-12-19 01:41:20'),
(150, 40, 488, JSON_ARRAY('B6'), 96000.00, 'confirmed', 'paid', 'BK1766108876267', 'https://quickchart.io/qr?text=BK1766108876267&size=300&margin=2', 0, '2025-12-19 01:47:55', '2025-12-19 01:49:48'),
(151, 40, 487, JSON_ARRAY('C8'), 80750.00, 'confirmed', 'paid', 'BK1766112628578', 'https://chart.googleapis.com/chart?cht=qr&chs=300x300&chl=BK1766112628578', 0, '2025-12-19 02:50:28', '2025-12-19 02:52:37'),
(152, 40, 478, JSON_ARRAY('B7'), 80750.00, 'confirmed', 'paid', 'BK1766113177897', 'https://api.qrserver.com/v1/create-qr-code/?size=300x300&data=BK1766113177897&format=png', 0, '2025-12-19 02:59:37', '2025-12-19 03:00:19'),
(153, 40, 479, JSON_ARRAY('H5'), 110500.00, 'confirmed', 'paid', 'BK1766113693097', 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAASwAAAEsAQMAAABDsxw2AAAABlBMVEX///8AAABVwtN+AAAACXBIWXMAAA7EAAAOxAGVKw4bAAABO0lEQVRoge3ZvRHCMAwFYHEpXDICo3g0GI1RMkJKF1yE9WPshIOk13sVOF86nS0rROdy555FFib9+bgM6zyDBWZrq5WpsiyLhW7CSntwBQvOkjxbldFQSKU+r3mBgXWWZZlaIYGBfRcSGNgX2xxG9Ueqy3RwZoGB7Rj3KJtaVzMELDDbR3ek44CFYa2QVm94ybYaPcq8sBawyExPHd1aXq2LSf6mdTmSGSwu03alsqFdkf9sXUxm33rAwP4zb3BVX/kpK36hsoBFZ3o4zaI/o/5ihZT6lRssMNsmtzEdsw5hnuRDGLCw7M49PshN/W0/nAgsMNvM3/ZbS7a3wcBOsOGLgF6pP2M535EIDGxgtL1ie8DAaP/d2QIG1mpl2Go09rmQf3x3BgvDuGex9qTYPE7qqx9GYGB/2bm8Ab+gPCNQwvvOAAAAAElFTkSuQmCC', 0, '2025-12-19 03:08:12', '2025-12-19 03:08:52'),
(154, 36, 511, JSON_ARRAY('A1'), 85000.00, 'confirmed', 'paid', 'BK1766115918875', 'https://api.qrserver.com/v1/create-qr-code/?size=300x300&data=BK1766115918875&format=png', 0, '2025-12-19 03:38:03', '2025-12-19 03:39:10'),
(155, 2, 554767600, JSON_ARRAY('A1'), 80000.00, 'confirmed', 'paid', 'BK1766471690122', 'https://api.qrserver.com/v1/create-qr-code/?size=300x300&data=BK1766471690122&format=png', 0, '2025-12-23 06:27:25', '2025-12-23 06:28:11'),
(156, 36, 554767600, JSON_ARRAY('A2'), 80000.00, 'confirmed', 'paid', 'BK1766471815830', 'https://api.qrserver.com/v1/create-qr-code/?size=300x300&data=BK1766471815830&format=png', 0, '2025-12-23 06:29:31', '2025-12-23 06:29:55');

-- ==================== PAYMENTS TABLE ====================
CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    payment_method VARCHAR(100),
    transaction_id VARCHAR(255) UNIQUE,
    payment_status VARCHAR(50) DEFAULT 'pending',
    payment_date DATETIME,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO payments (id, booking_id, amount, payment_method, transaction_id, payment_status, payment_date, created_at) VALUES
(62, 145, 102000.00, 'vnpay', '145_1765993682124', 'completed', '2025-12-17 17:49:13', '2025-12-17 17:48:02'),
(63, 146, 201875.00, 'vnpay', '146_1766051940731', 'pending', NULL, '2025-12-18 09:59:00'),
(64, 147, 153900.00, 'vnpay', '147_1766052002001', 'pending', NULL, '2025-12-18 10:00:02'),
(65, 148, 142500.00, 'vnpay', '148_1766052139203', 'completed', '2025-12-18 10:03:38', '2025-12-18 10:02:19'),
(66, 149, 107100.00, 'vnpay', '149_1766108422077', 'completed', '2025-12-19 01:41:19', '2025-12-19 01:40:22'),
(67, 150, 96000.00, 'vnpay', '150_1766108877350', 'completed', '2025-12-19 01:49:48', '2025-12-19 01:47:57'),
(68, 151, 80750.00, 'vnpay', '151_1766112630498', 'completed', '2025-12-19 02:52:36', '2025-12-19 02:50:30'),
(69, 152, 80750.00, 'vnpay', '152_1766113178475', 'completed', '2025-12-19 03:00:18', '2025-12-19 02:59:38'),
(70, 153, 110500.00, 'vnpay', '153_1766113695627', 'completed', '2025-12-19 03:08:52', '2025-12-19 03:08:15'),
(71, 154, 85000.00, 'vnpay', '154_1766115487129', 'completed', '2025-12-19 03:39:10', '2025-12-19 03:38:07'),
(72, 155, 80000.00, 'vnpay', '155_1766471246852', 'completed', '2025-12-23 06:28:11', '2025-12-23 06:27:26'),
(73, 156, 80000.00, 'vnpay', '156_1766471372174', 'completed', '2025-12-23 06:29:55', '2025-12-23 06:29:32');

-- ==================== SEAT LOCKS TABLE ====================
CREATE TABLE seat_locks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    showtime_id BIGINT NOT NULL,
    seat_id VARCHAR(50) NOT NULL,
    user_session VARCHAR(255) NOT NULL,
    expires_at DATETIME NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (showtime_id) REFERENCES showtimes(id) ON DELETE CASCADE,
    UNIQUE KEY unique_seat_lock (showtime_id, seat_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== TICKET PRICES TABLE ====================
CREATE TABLE ticket_prices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    content LONGTEXT,
    image_url TEXT,
    status VARCHAR(50) DEFAULT 'active',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== FESTIVALS TABLE ====================
CREATE TABLE festivals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    slug VARCHAR(255) UNIQUE NOT NULL,
    summary TEXT,
    content LONGTEXT,
    location VARCHAR(255),
    start_date DATETIME,
    end_date DATETIME,
    organizer VARCHAR(100),
    image_url TEXT,
    status VARCHAR(50) DEFAULT 'draft',
    views INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_festivals_slug (slug),
    KEY idx_festivals_status (status, start_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO festivals (id, title, slug, summary, content, location, start_date, end_date, organizer, image_url, status, views, created_at, updated_at) VALUES
(532722475, 'Liên hoan phim Châu Âu tại Trung tâm Chiếu phim Quốc gia', 'a-a', 'Liên hoan phim Châu Âu tại Trung tâm Chiếu phim Quốc gia', '<p class=\"ql-align-justify\">Từ 14–27.11.2024, Liên hoan phim Châu Âu (EUFF)</p>', 'Hà Nội', '2025-12-19 00:00:00', '2026-01-18 23:59:59', 'NCC', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/festivals/1766056988915-p18nvi.jpg', 'upcoming', 0, '2025-12-18 11:23:11', '2025-12-18 11:23:11'),
(541575100, 'LIÊN HOAN PHIM ĐỨC KINOFEST TẠI HÀ NỘI (30/10 - 02/11/2025)', 'a', 'Đặc biệt, KinoFest 2025 còn giới thiệu các tác phẩm đến từ những nhà làm phim trẻ Đức – Việt', '<p class=\"ql-align-justify\">Liên hoan phim KinoFest 2025</p>', 'Hà Nội', '2025-12-18 00:00:00', '2026-01-17 23:59:59', 'NCC', 'https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/festivals/1766056325936-md6xjm.png', 'upcoming', 0, '2025-12-18 11:13:06', '2025-12-18 11:13:06');

-- ==================== FAVORITES TABLE ====================
CREATE TABLE favorites (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    movie_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (movie_id) REFERENCES movies(id) ON DELETE CASCADE,
    UNIQUE KEY unique_favorite (user_id, movie_id),
    KEY idx_favorites_user (user_id),
    KEY idx_favorites_movie (movie_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO favorites (id, user_id, movie_id, created_at) VALUES
(28, 36, 2, '2025-12-20 17:26:38'),
(29, 36, 1, '2025-12-20 17:26:40');


-- duplicate index removed: CREATE INDEX idx_movies_status ON movies(status);
-- duplicate index removed: CREATE INDEX idx_movies_release_date ON movies(release_date);
-- duplicate index removed: CREATE INDEX idx_users_email ON users(email);
-- duplicate index removed: CREATE INDEX idx_banners_status ON banners(status, display_order);
-- duplicate index removed: CREATE INDEX idx_news_slug ON news(slug);
-- duplicate index removed: CREATE INDEX idx_news_status ON news(status, publish_date);
-- duplicate index removed: CREATE INDEX idx_showtimes_screen ON showtimes(screen_id);
-- duplicate index removed: CREATE INDEX idx_festivals_slug ON festivals(slug);
-- duplicate index removed: CREATE INDEX idx_festivals_status ON festivals(status, start_date);
-- duplicate index removed: CREATE INDEX idx_favorites_user ON favorites(user_id);
-- duplicate index removed: CREATE INDEX idx_favorites_movie ON favorites(movie_id);

-- ==================== COMPLETE ====================
-- All tables, data, and indexes created successfully!
SET FOREIGN_KEY_CHECKS=1;

UPDATE users SET role = 'ROLE_ADMIN' WHERE role = 'ADMIN';
UPDATE users SET role = 'ROLE_USER' WHERE role = 'USER';

UPDATE users SET status = 'ACTIVE' WHERE status = 'active';
UPDATE users SET status = 'INACTIVE' WHERE status = 'inactive';

-- ==================== SPRING BOOT V2 ENHANCEMENTS ====================
-- These additions keep the legacy data while normalizing the schema used by
-- the Thymeleaf/Spring Boot application.
SET FOREIGN_KEY_CHECKS=0;

UPDATE users SET role = 'ROLE_ADMIN' WHERE lower(role) = 'admin';
UPDATE users SET role = 'ROLE_USER' WHERE lower(role) = 'user';
UPDATE users SET status = 'ACTIVE' WHERE lower(status) = 'active';
UPDATE users SET status = 'INACTIVE' WHERE lower(status) = 'inactive';
UPDATE users SET password = '$2a$12$IMyOd/Qm7blqZVsW7r2YYObqebptcijdA804M4agaG/HODwHm6fUi' WHERE password = 'admin123';
UPDATE users SET password = '$2a$12$UN1FFUqzimtT0OC06WLvnu3FjzUqcqY7fXhAkmeBqjeJ1VmEklvq2' WHERE password = 'user123';
UPDATE users SET password = '$2a$12$n817g91fcUQIPFj9GFrMX.OchfkMQGTmNwsuROO.eRcYkHo.FsiDm' WHERE password = 'test123';
UPDATE users SET password = '$2a$12$DB1T0QdXRFxSyirXzoSnMu4FF.o3q2Dyvw4jWqW6z1LTGt2XWQ.Pa' WHERE password = 'john123';
UPDATE users SET password = '$2a$12$Z.eFd0kqAbZozY4NzqZEtuY/PQJ3aD761V8SATRtA3iM8ySVJAnG.' WHERE password = '123456';
UPDATE users SET password = '$2a$12$1gl4UGb6McZNKkfhTC28buFzzTq/U7c/Dc4RMlYhKE5C3amlfk2SC' WHERE password = '123123';
UPDATE users SET password = '$2a$12$hDHgSCgmf3Qa2OV2gSUfKeL2pa2LVj7VlJUPFcz7/nY0TYxaf/dVO' WHERE password = '123456789';

UPDATE movies
SET status = CASE status
    WHEN 'NOW_SHOWING' THEN 'now-showing'
    WHEN 'COMING_SOON' THEN 'coming-soon'
    WHEN 'ENDED' THEN 'ended'
    ELSE lower(status)
END;

ALTER TABLE genres ADD COLUMN updated_at DATETIME NULL AFTER created_at;
UPDATE genres SET updated_at = created_at WHERE updated_at IS NULL;
ALTER TABLE genres MODIFY updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP;

CREATE TABLE theaters (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    address VARCHAR(1000) NOT NULL,
    city VARCHAR(255) NOT NULL,
    phone VARCHAR(50),
    latitude DOUBLE,
    longitude DOUBLE,
    status VARCHAR(50) DEFAULT 'active',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,
    KEY idx_theaters_city (city)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO theaters (id, name, address, city, phone, latitude, longitude, status, created_at, updated_at) VALUES
(1, 'NCC Cinema Hà Nội', '87 Láng Hạ, Ba Đình, Hà Nội', 'Hà Nội', '02435141791', 21.0187, 105.8152, 'active', NOW(), NOW()),
(2, 'NCC Cinema TP. Hồ Chí Minh', '135 Hai Bà Trưng, Quận 1, TP. Hồ Chí Minh', 'TP. Hồ Chí Minh', '02838222224', 10.7804, 106.6993, 'active', NOW(), NOW()),
(3, 'NCC Cinema Đà Nẵng', '255 Hùng Vương, Hải Châu, Đà Nẵng', 'Đà Nẵng', '02363668888', 16.0678, 108.2208, 'active', NOW(), NOW());

CREATE TABLE theater_facilities (
    theater_id BIGINT NOT NULL,
    facility VARCHAR(255),
    KEY idx_theater_facilities_theater (theater_id),
    CONSTRAINT fk_theater_facilities_theater FOREIGN KEY (theater_id) REFERENCES theaters(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO theater_facilities (theater_id, facility) VALUES
(1, 'IMAX'), (1, 'Dolby Atmos'), (1, 'Premium'), (1, 'Parking'),
(2, '4DX'), (2, 'Dolby Atmos'), (2, 'Premium'),
(3, 'Premium'), (3, 'Parking');

ALTER TABLE screens ADD COLUMN theater_id BIGINT NULL AFTER id;
ALTER TABLE screens ADD COLUMN type VARCHAR(255) NULL AFTER name;
ALTER TABLE screens ADD COLUMN seat_rows INT NULL AFTER type;
ALTER TABLE screens ADD COLUMN seats_per_row INT NULL AFTER seat_rows;

UPDATE screens
SET
    theater_id = CASE
        WHEN id IN (3, 4, 5) THEN 1
        WHEN id IN (6, 454353154) THEN 2
        ELSE 3
    END,
    type = COALESCE(screen_type, 'Standard'),
    seat_rows = CASE
        WHEN JSON_VALID(seat_layout) AND JSON_TYPE(JSON_EXTRACT(seat_layout, '$.rows')) = 'INTEGER'
            THEN CAST(JSON_UNQUOTE(JSON_EXTRACT(seat_layout, '$.rows')) AS UNSIGNED)
        ELSE GREATEST(1, CEIL(COALESCE(total_seats, 100) / 10))
    END,
    seats_per_row = CASE
        WHEN JSON_VALID(seat_layout) AND JSON_TYPE(JSON_EXTRACT(seat_layout, '$.columns')) = 'INTEGER'
            THEN CAST(JSON_UNQUOTE(JSON_EXTRACT(seat_layout, '$.columns')) AS UNSIGNED)
        ELSE 10
    END;

ALTER TABLE screens MODIFY theater_id BIGINT NOT NULL;
ALTER TABLE screens MODIFY updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE screens ADD CONSTRAINT fk_screens_theater FOREIGN KEY (theater_id) REFERENCES theaters(id) ON DELETE CASCADE;
CREATE INDEX idx_screens_theater ON screens(theater_id);

ALTER TABLE showtimes ADD COLUMN theater_id BIGINT NULL AFTER movie_id;
ALTER TABLE showtimes ADD COLUMN language VARCHAR(255) DEFAULT 'Phụ đề Việt' AFTER format;
ALTER TABLE showtimes ADD COLUMN total_seats INT NULL AFTER available_seats;
ALTER TABLE showtimes ADD COLUMN cleaning_time_minutes INT DEFAULT 15 NULL AFTER show_time;
ALTER TABLE showtimes ADD COLUMN version BIGINT DEFAULT 0 NOT NULL AFTER updated_at;

UPDATE showtimes st
JOIN screens sc ON sc.id = st.screen_id
SET
    st.theater_id = sc.theater_id,
    st.total_seats = COALESCE(sc.total_seats, st.available_seats),
    st.language = 'Phụ đề Việt',
    st.cleaning_time_minutes = COALESCE(st.cleaning_time_minutes, 15);

ALTER TABLE showtimes MODIFY theater_id BIGINT NOT NULL;
ALTER TABLE showtimes MODIFY updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP;
UPDATE showtimes
SET status = CASE lower(status)
    WHEN 'active' THEN 'UPCOMING'
    WHEN 'inactive' THEN 'CANCELLED'
    WHEN 'sold-out' THEN 'SOLD_OUT'
    WHEN 'cancelled' THEN 'CANCELLED'
    WHEN 'ended' THEN 'ENDED'
    WHEN 'upcoming' THEN 'UPCOMING'
    WHEN 'now_showing' THEN 'NOW_SHOWING'
    WHEN 'now-showing' THEN 'NOW_SHOWING'
    ELSE 'UPCOMING'
END;
ALTER TABLE showtimes ADD CONSTRAINT fk_showtimes_theater FOREIGN KEY (theater_id) REFERENCES theaters(id) ON DELETE CASCADE;
CREATE INDEX idx_showtimes_movie_date ON showtimes(movie_id, show_date);
CREATE INDEX idx_showtimes_theater_date ON showtimes(theater_id, show_date);

CREATE TABLE movie_genres (
    movie_id BIGINT NOT NULL,
    genre_id BIGINT NOT NULL,
    PRIMARY KEY (movie_id, genre_id),
    CONSTRAINT fk_movie_genres_movie FOREIGN KEY (movie_id) REFERENCES movies(id) ON DELETE CASCADE,
    CONSTRAINT fk_movie_genres_genre FOREIGN KEY (genre_id) REFERENCES genres(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO movie_genres (movie_id, genre_id)
SELECT m.id, g.id
FROM movies m
JOIN genres g ON FIND_IN_SET(g.id, REPLACE(COALESCE(m.genre_ids, ''), ' ', '')) > 0;

CREATE TABLE movie_cast_members (
    movie_id BIGINT NOT NULL,
    cast_member VARCHAR(1000),
    KEY idx_movie_cast_members_movie (movie_id),
    CONSTRAINT fk_movie_cast_members_movie FOREIGN KEY (movie_id) REFERENCES movies(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO movie_cast_members (movie_id, cast_member)
SELECT id, cast FROM movies WHERE cast IS NOT NULL AND cast <> '';

ALTER TABLE bookings ADD COLUMN payment_method VARCHAR(100) NULL AFTER total_price;
ALTER TABLE bookings ADD COLUMN booking_date DATETIME NULL AFTER payment_status;
ALTER TABLE bookings ADD COLUMN expiry_time DATETIME NULL AFTER booking_code;
ALTER TABLE bookings ADD COLUMN cancelled_at DATETIME NULL AFTER expiry_time;
ALTER TABLE bookings ADD COLUMN refund_amount DECIMAL(10, 2) NULL AFTER cancelled_at;

UPDATE bookings
SET
    booking_date = created_at,
    payment_method = CASE WHEN payment_status IN ('paid', 'completed') THEN 'VnPay' ELSE NULL END,
    booking_status = CASE lower(booking_status)
        WHEN 'confirmed' THEN 'PAID'
        WHEN 'pending' THEN 'PENDING'
        WHEN 'cancelled' THEN 'CANCELLED'
        WHEN 'failed' THEN 'FAILED'
        ELSE 'PENDING'
    END,
    payment_status = CASE lower(payment_status)
        WHEN 'paid' THEN 'SUCCESS'
        WHEN 'completed' THEN 'SUCCESS'
        WHEN 'pending' THEN 'PENDING'
        WHEN 'failed' THEN 'FAILED'
        WHEN 'refunded' THEN 'REFUNDED'
        WHEN 'cancelled' THEN 'CANCELLED'
        ELSE 'PENDING'
    END;

ALTER TABLE bookings MODIFY updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP;

CREATE TABLE booking_seats (
    booking_id BIGINT NOT NULL,
    seat_id VARCHAR(255),
    KEY idx_booking_seats_booking (booking_id),
    CONSTRAINT fk_booking_seats_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO booking_seats (booking_id, seat_id)
SELECT b.id, jt.seat_id
FROM bookings b
JOIN JSON_TABLE(b.seats, '$[*]' COLUMNS (seat_id VARCHAR(255) PATH '$')) jt;

ALTER TABLE payments ADD COLUMN updated_at DATETIME NULL AFTER created_at;
UPDATE payments SET updated_at = created_at WHERE updated_at IS NULL;
UPDATE payments
SET payment_status = CASE lower(payment_status)
    WHEN 'paid' THEN 'SUCCESS'
    WHEN 'completed' THEN 'SUCCESS'
    WHEN 'pending' THEN 'PENDING'
    WHEN 'failed' THEN 'FAILED'
    WHEN 'refunded' THEN 'REFUNDED'
    WHEN 'cancelled' THEN 'CANCELLED'
    ELSE 'PENDING'
END;
ALTER TABLE payments MODIFY updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP;

INSERT INTO promotions (title, description, discount, discount_type, valid_from, valid_to, image_url, terms, status, created_at, updated_at, content)
VALUES
('Ưu đãi thành viên NCC', 'Giảm 10% cho thành viên đặt vé trực tuyến', 10.00, 'percentage', NOW(), DATE_ADD(NOW(), INTERVAL 180 DAY), NULL, 'Áp dụng cho tài khoản đã đăng nhập', 'active', NOW(), NOW(), '<p>Ưu đãi áp dụng cho tất cả phim đang chiếu tại hệ thống NCC Cinema.</p>'),
('Combo cuối tuần', 'Combo bắp nước giá tốt cho suất chiếu cuối tuần', 79000.00, 'fixed', NOW(), DATE_ADD(NOW(), INTERVAL 90 DAY), NULL, 'Không quy đổi thành tiền mặt', 'active', NOW(), NOW(), '<p>Áp dụng thứ 6, thứ 7 và chủ nhật.</p>');

INSERT INTO news (title, slug, summary, content, author, category, image_url, publish_date, status, views, created_at, updated_at)
VALUES
('NCC Cinema nâng cấp hệ thống đặt vé', 'ncc-cinema-nang-cap-he-thong-dat-ve', 'Hệ thống đặt vé mới hỗ trợ Spring Boot, Thymeleaf và bảo mật BCrypt.', '<p>NCC Cinema triển khai phiên bản đặt vé mới, tối ưu tốc độ, bảo mật và trải nghiệm đặt vé.</p>', 'Admin', 'system', NULL, NOW(), 'published', 0, NOW(), NOW());

SET FOREIGN_KEY_CHECKS=1;


ALTER TABLE bookings
    ADD COLUMN cancelled_at DATETIME NULL;

ALTER TABLE bookings
    ADD COLUMN refund_amount DECIMAL(10,2) NULL DEFAULT 0;

ALTER TABLE showtimes
    ADD COLUMN cleaning_time_minutes INT NOT NULL DEFAULT 15;

UPDATE showtimes
SET
    show_date = '2026-05-08',
    show_time = '19:00:00',
    status = 'NOW_SHOWING'
WHERE id = 466;


CREATE TABLE IF NOT EXISTS user_favorite_movies (
                                                    user_id BIGINT NOT NULL,
                                                    movie_id BIGINT NOT NULL,
                                                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                                    PRIMARY KEY (user_id, movie_id),
                                                    CONSTRAINT fk_user_favorite_movies_user
                                                        FOREIGN KEY (user_id) REFERENCES users (id)
                                                            ON DELETE CASCADE,
                                                    CONSTRAINT fk_user_favorite_movies_movie
                                                        FOREIGN KEY (movie_id) REFERENCES movies (id)
                                                            ON DELETE CASCADE
);

CREATE INDEX idx_user_favorite_movies_movie
    ON user_favorite_movies (movie_id);
