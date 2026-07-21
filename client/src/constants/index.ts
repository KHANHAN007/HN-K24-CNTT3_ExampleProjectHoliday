// Movie Status
export const MOVIE_STATUS = {
  NOW_SHOWING: 'now-showing',
  COMING_SOON: 'coming-soon',
  SPECIAL_SCREENING: 'special-screening',
};

export const MOVIE_STATUS_LABELS = {
  [MOVIE_STATUS.NOW_SHOWING]: 'Đang chiếu',
  [MOVIE_STATUS.COMING_SOON]: 'Sắp chiếu',
  [MOVIE_STATUS.SPECIAL_SCREENING]: 'Suất chiếu đặc biệt',
};

// Booking Status
export const BOOKING_STATUS = {
  PENDING: 'pending',
  CONFIRMED: 'confirmed',
  CANCELLED: 'cancelled',
  EXPIRED: 'expired',
};

export const BOOKING_STATUS_LABELS = {
  [BOOKING_STATUS.PENDING]: 'Chờ xác nhận',
  [BOOKING_STATUS.CONFIRMED]: 'Đã xác nhận',
  [BOOKING_STATUS.CANCELLED]: 'Đã hủy',
  [BOOKING_STATUS.EXPIRED]: 'Hết hạn',
};

// Payment Status
export const PAYMENT_STATUS = {
  PENDING: 'pending',
  COMPLETED: 'completed',
  FAILED: 'failed',
  REFUNDED: 'refunded',
};

export const PAYMENT_STATUS_LABELS = {
  [PAYMENT_STATUS.PENDING]: 'Đang xử lý',
  [PAYMENT_STATUS.COMPLETED]: 'Thành công',
  [PAYMENT_STATUS.FAILED]: 'Thất bại',
  [PAYMENT_STATUS.REFUNDED]: 'Đã hoàn tiền',
};

// Payment Methods
export const PAYMENT_METHODS = {
  VIETQR: 'VietQR',
  VNPAY: 'VNPay',
  VIETTEL_MONEY: 'Viettel Money',
  PAYOO: 'Payoo',
};

export const PAYMENT_METHOD_ICONS = {
  [PAYMENT_METHODS.VIETQR]: '💳',
  [PAYMENT_METHODS.VNPAY]: '📱',
  [PAYMENT_METHODS.VIETTEL_MONEY]: '💰',
  [PAYMENT_METHODS.PAYOO]: '💵',
};

// Seat Types
export const SEAT_TYPES = {
  STANDARD: 'standard',
  VIP: 'vip',
  COUPLE: 'couple',
};

export const SEAT_TYPE_LABELS = {
  [SEAT_TYPES.STANDARD]: 'Ghế thường',
  [SEAT_TYPES.VIP]: 'Ghế VIP',
  [SEAT_TYPES.COUPLE]: 'Ghế đôi',
};

export const SEAT_TYPE_COLORS = {
  [SEAT_TYPES.STANDARD]: '#95a5a6',
  [SEAT_TYPES.VIP]: '#f39c12',
  [SEAT_TYPES.COUPLE]: '#e74c3c',
};

// Seat Status
export const SEAT_STATUS = {
  AVAILABLE: 'available',
  SELECTED: 'selected',
  BOOKED: 'booked',
  RESERVED: 'reserved',
};

// Movie Ratings
export const MOVIE_RATINGS = {
  P: { label: 'P', description: 'Phù hợp với mọi lứa tuổi' },
  K: { label: 'K', description: 'Dưới 13 tuổi có người giám hộ' },
  T13: { label: 'T13', description: 'Từ 13 tuổi trở lên' },
  T16: { label: 'T16', description: 'Từ 16 tuổi trở lên' },
  T18: { label: 'T18', description: 'Từ 18 tuổi trở lên' },
  C: { label: 'C', description: 'Cấm chiếu' },
};

// Movie Genres
export const MOVIE_GENRES = [
  'Hành động',
  'Phiêu lưu',
  'Hoạt hình',
  'Hài',
  'Tội phạm',
  'Tài liệu',
  'Chính kịch',
  'Gia đình',
  'Giả tưởng',
  'Kinh dị',
  'Bí ẩn',
  'Lãng mạn',
  'Khoa học viễn tưởng',
  'Thần thoại',
  'Chiến tranh',
];

// News Categories
export const NEWS_CATEGORIES = {
  EVENT: 'event',
  MOVIE_REVIEW: 'movie-review',
  INTERVIEW: 'interview',
  INDUSTRY_NEWS: 'industry-news',
  PROMOTION: 'promotion',
};

export const NEWS_CATEGORY_LABELS = {
  [NEWS_CATEGORIES.EVENT]: 'Sự kiện',
  [NEWS_CATEGORIES.MOVIE_REVIEW]: 'Review phim',
  [NEWS_CATEGORIES.INTERVIEW]: 'Phỏng vấn',
  [NEWS_CATEGORIES.INDUSTRY_NEWS]: 'Tin ngành',
  [NEWS_CATEGORIES.PROMOTION]: 'Khuyến mãi',
};

// Cinema Facilities
export const CINEMA_FACILITIES = {
  IMAX: 'IMAX',
  FOUR_DX: '4DX',
  DOLBY_ATMOS: 'Dolby Atmos',
  GOLD_CLASS: 'Gold Class',
  STARIUM: 'Starium',
  PREMIUM: 'Premium',
};

// Showtime Formats
export const SHOWTIME_FORMATS = {
  TWO_D: '2D',
  THREE_D: '3D',
  IMAX: 'IMAX',
  IMAX_3D: 'IMAX 3D',
  FOUR_DX: '4DX',
};

// Language Options
export const LANGUAGE_OPTIONS = {
  SUBTITLED: 'Phụ đề',
  DUBBED: 'Lồng tiếng',
  ORIGINAL: 'Nguyên bản',
};

// Time Slots
export const TIME_SLOTS = [
  '09:00', '10:00', '11:00', '12:00',
  '13:00', '14:00', '15:00', '16:00',
  '17:00', '18:00', '19:00', '20:00',
  '21:00', '22:00', '23:00',
];

// Membership Levels
export const MEMBERSHIP_LEVELS = {
  BRONZE: 'bronze',
  SILVER: 'silver',
  GOLD: 'gold',
  PLATINUM: 'platinum',
};

export const MEMBERSHIP_LEVEL_LABELS = {
  [MEMBERSHIP_LEVELS.BRONZE]: 'Đồng',
  [MEMBERSHIP_LEVELS.SILVER]: 'Bạc',
  [MEMBERSHIP_LEVELS.GOLD]: 'Vàng',
  [MEMBERSHIP_LEVELS.PLATINUM]: 'Bạch kim',
};

// Validation Messages
export const VALIDATION_MESSAGES = {
  REQUIRED: 'Trường này là bắt buộc',
  EMAIL_INVALID: 'Email không hợp lệ',
  PHONE_INVALID: 'Số điện thoại không hợp lệ',
  PASSWORD_MIN_LENGTH: 'Mật khẩu phải có ít nhất 6 ký tự',
  PASSWORD_MISMATCH: 'Mật khẩu không khớp',
  SELECT_SEAT: 'Vui lòng chọn ghế',
  SELECT_PAYMENT: 'Vui lòng chọn phương thức thanh toán',
};

// Error Messages
export const ERROR_MESSAGES = {
  NETWORK_ERROR: 'Lỗi kết nối mạng. Vui lòng thử lại.',
  SERVER_ERROR: 'Lỗi server. Vui lòng thử lại sau.',
  NOT_FOUND: 'Không tìm thấy dữ liệu.',
  UNAUTHORIZED: 'Bạn cần đăng nhập để thực hiện thao tác này.',
  FORBIDDEN: 'Bạn không có quyền thực hiện thao tác này.',
  VALIDATION_ERROR: 'Dữ liệu không hợp lệ.',
  BOOKING_FAILED: 'Đặt vé thất bại. Vui lòng thử lại.',
  PAYMENT_FAILED: 'Thanh toán thất bại. Vui lòng thử lại.',
  SEAT_UNAVAILABLE: 'Ghế đã được đặt. Vui lòng chọn ghế khác.',
};

// Success Messages
export const SUCCESS_MESSAGES = {
  BOOKING_SUCCESS: 'Đặt vé thành công!',
  PAYMENT_SUCCESS: 'Thanh toán thành công!',
  LOGIN_SUCCESS: 'Đăng nhập thành công!',
  REGISTER_SUCCESS: 'Đăng ký thành công!',
  UPDATE_SUCCESS: 'Cập nhật thành công!',
  CANCEL_SUCCESS: 'Hủy thành công!',
};
