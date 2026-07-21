# Hướng Dẫn Convert CSS sang CSS Modules

## Đã Hoàn Thành
✅ Đổi tên file:
- `LoginPage.css` → `LoginPage.module.css`
- `RegisterPage.css` → `RegisterPage.module.css`  
- `MovieDetailPage.css` → `MovieDetailPage.module.css`

✅ Update imports trong các file tsx tương ứng

## Cần Làm Tiếp

### 1. Update tất cả className trong LoginPage.tsx

**Tìm và thay thế:**
```tsx
// CŨ:
className="login-container"
className="splash-screen"
className="splash-logo"
className="login-form-section"
className="introduction"
className="login-form-wrapper"
className="login-header"
className="forgot-password-section"
className="forgot-password-btn"
className="form-actions"
className="btn-secondary"
className="btn-primary"

// MỚI:
className={styles['login-container']}
className={styles['splash-screen']}
className={styles['splash-logo']}
className={styles['login-form-section']}
className={styles.introduction}
className={styles['login-form-wrapper']}
className={styles['login-header']}
className={styles['forgot-password-section']}
className={styles['forgot-password-btn']}
className={styles['form-actions']}
className={styles['btn-secondary']}
className={styles['btn-primary']}
```

### 2. Update tất cả className trong RegisterPage.tsx

**Tìm và thay thế:**
```tsx
// CŨ:
className="register-container"
className="splash-screen"  
className="splash-logo"
className="register-form-section"
className="introduction"
className="register-form-wrapper"
className="register-header"
className="form-row"
className="form-actions"
className="btn-secondary"
className="btn-primary"

// MỚI:
className={styles['register-container']}
className={styles['splash-screen']}
className={styles['splash-logo']}
className={styles['register-form-section']}
className={styles.introduction}
className={styles['register-form-wrapper']}
className={styles['register-header']}
className={styles['form-row']}
className={styles['form-actions']}
className={styles['btn-secondary']}
className={styles['btn-primary']}
```

### 3. Update tất cả className trong MovieDetailPage.tsx

**Tìm và thay thế:**
```tsx
// CŨ:
className="movie-detail-page"
className="movie-header"
className="movie-header-overlay"
className="movie-header-content"
className="movie-poster"
className="movie-rating"
className="movie-title"
className="movie-english-title"
className="movie-meta-info"
className="meta-item"
className="movie-description"
className="movie-info-grid"
className="movie-price-info"
className="price-list"
className="trailer-button"
className="showtimes-section"
className="showtimes-filters"
className="no-showtimes"
className="cinema-showtime-card"
className="cinema-info"
className="showtime-slots"
className="showtime-slot"
className="showtime-time"
className="showtime-room"
className="showtime-available"
className="loading-container"

// MỚI:
className={styles['movie-detail-page']}
className={styles['movie-header']}
className={styles['movie-header-overlay']}
className={styles['movie-header-content']}
className={styles['movie-poster']}
className={styles['movie-rating']}
className={styles['movie-title']}
className={styles['movie-english-title']}
className={styles['movie-meta-info']}
className={styles['meta-item']}
className={styles['movie-description']}
className={styles['movie-info-grid']}
className={styles['movie-price-info']}
className={styles['price-list']}
className={styles['trailer-button']}
className={styles['showtimes-section']}
className={styles['showtimes-filters']}
className={styles['no-showtimes']}
className={styles['cinema-showtime-card']}
className={styles['cinema-info']}
className={styles['showtime-slots']}
className={styles['showtime-slot']}
className={styles['showtime-time']}
className={styles['showtime-room']}
className={styles['showtime-available']}
className={styles['loading-container']}
```

## Lợi Ích CSS Modules

✅ **Scoped CSS**: Mỗi class chỉ áp dụng cho component của nó
✅ **Tránh Xung Đột**: Không lo class trùng tên giữa các component
✅ **Type Safety**: TypeScript có thể check tên class
✅ **Tree Shaking**: Loại bỏ CSS không dùng khi build

## Lưu Ý

1. **Inline styles vẫn giữ nguyên:**
   ```tsx
   style={{ opacity: showSplash ? 0 : 1 }}
   ```

2. **Ant Design classes giữ nguyên:**
   ```tsx
   <Form.Item name="email">
   ```

3. **Kết hợp nhiều classes:**
   ```tsx
   className={`${styles.btn} ${styles.primary}`}
   ```

## Các File Cần Convert Tiếp (nếu cần)

- HomePage.css → HomePage.module.css
- MoviesPage.css → MoviesPage.module.css
- BookingPage.css → BookingPage.module.css
- PaymentPage.css → PaymentPage.module.css
- Header.css → Header.module.css
- Footer.css → Footer.module.css
- MovieCard.css → MovieCard.module.css

Áp dụng cùng pattern như 3 file đã làm ở trên.
