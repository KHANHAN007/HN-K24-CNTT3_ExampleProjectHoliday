export interface Movie {
    id: number;
    title: string;
    englishTitle: string;
    description: string;
    director: string;
    cast: string[];
    genreIds: number[];
    duration: number;
    releaseDate: string;
    rating: string;
    language: string;
    poster: string;
    banner: string;
    logo?: string;
    trailer: string;
    status: 'now-showing' | 'coming-soon' | 'special-screening';
    screeningFormat: '2D' | '3D' | 'IMAX2D' | '4DX' | 'ScreenX';
    ageRating: 'P' | 'K' | 'T13' | 'T16' | 'T18' | 'C';
    views: number;
    createdAt: string;
    updatedAt: string;
}

export type HeroBanner =
    | { type: 'event', image: string, title?: string, link?: string }
    | { type: 'movie'; movie: Movie }

export interface Banner {
    id: number;
    type: 'movie' | 'event';
    title?: string;
    image?: string;
    link?: string;
    movieId?: number;
    order: number;
    status: 'active' | 'inactive';
    createdAt: string;
}
export interface Promotion {
    id: number;
    title: string;
    description: string;
    discount: number;
    discountType: 'percentage' | 'fixed';
    validFrom: string;
    validTo: string;
    image: string;
    terms: string;
    status: 'active' | 'inactive' | 'expired';
}
export interface News {
    id: number;
    title: string;
    slug: string;
    summary: string;
    content: string;
    image: string;
    category: string;
    publishDate: string;
    author: string;
    views: number;
}
export interface FilterParams {
    search?: string;
    status?: string;
    category?: string;
    city?: string;
    date?: string;
    [key: string]: any;
}

export interface Genre {
    id: number;
    name: string;
    slug: string;
    description: string;
}
export interface User {
    id: number;
    email: string;
    password?: string;
    firstName: string;
    lastName: string;
    phone: string;
    dateOfBirth: string;
    gender: 'male' | 'female' | 'other';
    role: 'admin' | 'user' | 'staff';
    membershipLevel: 'bronze' | 'silver' | 'gold' | 'platinum';
    points: number;
    avatar?: string;
    status: 'active' | 'inactive' | 'blocked';
    createdAt: string;
    updatedAt: string;
}

export interface LoginFormValues {
    email: string;
    password: string;
    remember?: boolean;
}

export interface TicketPrice {
    id: number;
    seatType: 'standard' | 'vip' | 'couple';
    dayType: 'weekday' | 'weekend' | 'holiday';
    screenType: 'IMAX' | '4DX' | '2D' | '3D';
    price: number;
}

export interface Rating {
    id: number;
    movieId: number;
    userId?: number;
    userName: string;
    rating: number;
    comment: string;
    createdAt: string;
}

export interface Festival {
    id: number;
    title: string;
    slug: string;
    description: string;
    startDate: string;
    endDate: string;
    venue: string;
    image: string;
    banner: string;
    movies: {
        title: string;
        country: string;
        duration: number;
        date: string;
    }[];
    status: 'upcoming' | 'ongoing' | 'ended';
}

export interface Payment {
    id: number;
    bookingId: number;
    userId: number;
    method: string;
    amount: number;
    status: 'pending' | 'completed' | 'failed' | 'refunded';
    transactionId: string;
    paymentDate: string;
    createdAt: string;
}

export interface RegisterFormValues {
    email: string;
    password: string;
    confirmPassword: string;
    firstName: string;
    lastName: string;
    phone: string;
    dateOfBirth: any;
    gender: 'male' | 'female' | 'other';
}

export interface Theater {
    id: number;
    name: string;
    address: string;
    city: string;
    phone: string;
    facilities: string[];
    coordinates: {
        lat: number;
        lng: number;
    };
    status: 'active' | 'inactive';
    createdAt: string;
}

export interface SeatLayout {
    rows: string[];
    seatsPerRow: number;
    vipRows: string[];
    coupleRows: string[];
}

export interface Screen {
    id: number;
    theaterId?: number;
    name: string;
    type: 'IMAX' | '4DX' | '2D' | '3D';
    screenType: 'IMAX' | '4DX' | '2D' | '3D' | 'Standard';
    rows: number;
    seatsPerRow: number;
    totalSeats: number;
    seatLayout?: SeatLayout | string;
    status: 'active' | 'inactive';
}

export interface Showtime {
    id: number;
    movieId: number;
    movieTitle?: string;
    theaterId?: number;
    theaterName?: string;
    screenId: number;
    screenName?: string;
    screenType?: string;
    date: string;
    time: string;
    showDate?: string; // API alias
    showTime?: string; // API alias
    format: string;
    language: string;
    availableSeats: number;
    totalSeats: number;
    bookedSeats?: string[];
    status: 'active' | 'inactive' | 'sold-out';
    createdAt: string;
}

export interface Seat {
    id: string;
    row: string;
    number: number;
    type: 'standard' | 'vip' | 'couple';
    price: number;
    status: 'available' | 'selected' | 'booked' | 'reserved';
}

export interface Booking {
    id: number;
    userId?: number;
    showtimeId: number;
    seatIds: string[];
    totalPrice: number;
    paymentMethod: string;
    bookingStatus: 'pending' | 'confirmed' | 'cancelled' | 'expired';
    paymentStatus: 'pending' | 'completed' | 'failed' | 'refunded';
    bookingDate: string;
    bookingCode: string;
    expiryTime: string;
    isUsed: boolean;
    createdAt: string;
    updatedAt: string;
    movieTitle?: string;
    theaterName?: string;
    screenName?: string;
    showDate?: string;
    showTime?: string;
    seats?: string[];
    qrCode?: string;
}

export interface SeatLock {
    seatId: string;
    userSession: string;
    expiresAt: string;
}

export interface SeatStatusResponse {
    showtimeId: number;
    lockedSeats: SeatLock[];
    bookedSeats: string[];
    timestamp: string;
}

export interface LockSeatsRequest {
    showtimeId: number;
    seatIds: string[];
    userSession: string;
}

export interface LockSeatsResponse {
    success: boolean;
    lockedSeats?: string[];
    expiresAt?: string;
    expiresIn?: number;
    error?: string;
}

export interface VNPayPaymentRequest {
    bookingId: number;
    amount: number;
    orderInfo?: string;
    ipAddr?: string;
}

export interface VNPayPaymentResponse {
    success: boolean;
    paymentUrl: string;
    transactionRef: string;
}

export interface VNPayCallbackResponse {
    success: boolean;
    isValidSignature: boolean;
    orderId: string;
    amount: number;
    responseCode: string;
    transactionNo?: string;
    message: string;
}

export interface SeatsResponse {
    showtimeId: number;
    screenId: number;
    screenName: string;
    totalSeats: number;
    availableSeats: number;
    seats: Seat[];
}

export interface TicketData {
    bookingId: number;
    bookingCode: string;
    bookingStatus: string;
    paymentStatus: string;
    qrCode: string;

    // Movie info
    movieTitle: string;
    moviePoster: string;
    movieDuration: number;
    movieRating: string;

    // Showtime info
    showDate: string;
    showTime: string;
    price: number;

    // Theater info
    theaterName: string;
    theaterAddress: string;
    screenName: string;
    screenType: string;

    // Seats & pricing
    seats: string[];
    totalPrice: number;

    // User info
    userName: string;
    userEmail: string;

    // Timestamps
    bookingDate: string;
}

export interface QRCodeResponse {
    success: boolean;
    qrCodeUrl: string;
    qrData: any;
    bookingCode: string;
}

export interface VerifyTicketResponse {
    valid: boolean;
    bookingCode?: string;
    movieTitle?: string;
    theater?: string;
    screen?: string;
    showDate?: string;
    showTime?: string;
    seats?: string[];
    isUsed?: boolean;
    bookingStatus?: string;
    paymentStatus?: string;
    error?: string;
}
