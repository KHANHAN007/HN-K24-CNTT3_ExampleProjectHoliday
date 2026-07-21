import axiosInstance from './axios';
import type { AxiosResponse } from 'axios';
import { Banner, FilterParams, Genre, Movie, News, Payment, Promotion, Screen, Seat, SeatsResponse, Showtime, Theater, User } from 'src/types';
import { bookingsApi } from './api/bookings.api';

export const genresApi = {
    getAll: (): Promise<AxiosResponse<Genre[]>> =>
        axiosInstance.get('/genres'),
    getById: (id: number): Promise<AxiosResponse<Genre>> =>
        axiosInstance.get(`/genres/${id}`),
};

export const moviesApi = {
    getAll: (params?: FilterParams): Promise<AxiosResponse<Movie[]>> =>
        axiosInstance.get('/movies', { params }),
    getById: (id: number): Promise<AxiosResponse<Movie>> =>
        axiosInstance.get(`/movies/${id}`),
    create: (data: Partial<Movie>): Promise<AxiosResponse<Movie>> =>
        axiosInstance.post('/movies', data),
    update: (id: number, data: Partial<Movie>): Promise<AxiosResponse<Movie>> =>
        axiosInstance.patch(`/movies/${id}`, data),
    delete: (id: number): Promise<AxiosResponse<void>> =>
        axiosInstance.delete(`/movies/${id}`),
    getByTheater: (theaterId: number, params?: FilterParams): Promise<AxiosResponse<Movie[]>> =>
        axiosInstance.get(`/theaters/${theaterId}/movies`, { params }),
    getNowShowing: (): Promise<AxiosResponse<Movie[]>> =>
        axiosInstance.get('/movies', { params: { status: 'now-showing' } }),
    getComingSoon: (): Promise<AxiosResponse<Movie[]>> =>
        axiosInstance.get('/movies', { params: { status: 'coming-soon' } }),
};

export const favoritesApi = {
    getMovies: (): Promise<AxiosResponse<Movie[]>> =>
        axiosInstance.get('/favorites/movies'),
    getMovieIds: (): Promise<AxiosResponse<number[]>> =>
        axiosInstance.get('/favorites/movie-ids'),
    toggleMovie: (movieId: number): Promise<AxiosResponse<{ favorite: boolean; message: string }>> =>
        axiosInstance.post(`/favorites/movies/${movieId}/toggle`),
};

export const promotionsApi = {
    getAll: (params?: FilterParams): Promise<AxiosResponse<Promotion[]>> =>
        axiosInstance.get('/promotions', { params }),
    getById: (id: number): Promise<AxiosResponse<Promotion>> =>
        axiosInstance.get(`/promotions/${id}`),
    getActive: (): Promise<AxiosResponse<Promotion[]>> =>
        axiosInstance.get('/promotions', { params: { status: 'active' } }),
};

export const newsApi = {
    getAll: (params?: FilterParams): Promise<AxiosResponse<News[]>> =>
        axiosInstance.get('/news', { params }),
    getById: (id: number): Promise<AxiosResponse<News>> =>
        axiosInstance.get(`/news/${id}`),
    getBySlug: async (slug: string): Promise<News> => {
        const res = await axiosInstance.get<News[]>('/news', { params: { slug } });
        return res.data[0];
    },
    getByCategory: (category: string): Promise<AxiosResponse<News[]>> =>
        axiosInstance.get('/news', { params: { category } }),
    getLatest: (limit: number = 6): Promise<AxiosResponse<News[]>> =>
        axiosInstance.get('/news', { params: { _sort: 'publishDate', _order: 'desc', _limit: limit } }),
};

export const bannersApi = {
    getAll: (): Promise<AxiosResponse<Banner[]>> =>
        axiosInstance.get('/banners'),
    getActive: (): Promise<AxiosResponse<Banner[]>> =>
        axiosInstance.get('/banners', { params: { status: 'active', _sort: 'order', _order: 'asc' } }),
    getById: (id: number): Promise<AxiosResponse<Banner>> =>
        axiosInstance.get(`/banners/${id}`),
    create: (data: Omit<Banner, 'id' | 'createdAt'>): Promise<AxiosResponse<Banner>> =>
        axiosInstance.post('/banners', {
            ...data,
            createdAt: new Date().toISOString(),
        }),
    update: (id: number, data: Partial<Banner>): Promise<AxiosResponse<Banner>> =>
        axiosInstance.patch(`/banners/${id}`, data),
    delete: (id: number): Promise<AxiosResponse<void>> =>
        axiosInstance.delete(`/banners/${id}`),
    updateOrder: (id: number, order: number): Promise<AxiosResponse<Banner>> =>
        axiosInstance.patch(`/banners/${id}`, { order }),
};

export const authApi = {
    login: (credentials: { email: string; password: string }): Promise<AxiosResponse<{ user: User; token: string }>> =>
        axiosInstance.post('/auth/login', credentials),
    register: (data: Partial<User>): Promise<AxiosResponse<{ user: User; token: string }>> =>
        axiosInstance.post('/auth/register', data),
    logout: (): Promise<AxiosResponse<void>> =>
        axiosInstance.post('/auth/logout'),
    refreshToken: (): Promise<AxiosResponse<{ token: string }>> =>
        axiosInstance.post('/auth/refresh-token'),
    verifyEmail: (data: { email: string; otp: string }): Promise<AxiosResponse<{ message: string }>> =>
        axiosInstance.post('/auth/verify-email', data),
    resendOTP: (data: { email: string }): Promise<AxiosResponse<{ message: string }>> =>
        axiosInstance.post('/auth/resend-otp', data),
    forgotPassword: (data: { email: string }): Promise<AxiosResponse<{ message: string }>> =>
        axiosInstance.post('/auth/forgot-password', data),
    resetPassword: (data: { token: string; password: string }): Promise<AxiosResponse<{ message: string }>> =>
        axiosInstance.post('/auth/reset-password', data),
};

export const showtimesApi = {
    getAll: (params?: FilterParams): Promise<AxiosResponse<Showtime[]>> =>
        axiosInstance.get('/showtimes', { params }),
    getById: (id: number): Promise<AxiosResponse<Showtime>> =>
        axiosInstance.get(`/showtimes/${id}`),
    getByMovie: (movieId: number, params?: FilterParams): Promise<AxiosResponse<Showtime[]>> =>
        axiosInstance.get(`/showtimes/movie/${movieId}`, { params }),
    getByTheater: (theaterId: number, params?: FilterParams): Promise<AxiosResponse<Showtime[]>> =>
        axiosInstance.get('/showtimes', { params: { theaterId, ...params } }),
    getByMovieAndTheater: (movieId: number, theaterId: number, params?: FilterParams): Promise<AxiosResponse<Showtime[]>> =>
        axiosInstance.get('/showtimes', { params: { movieId, theaterId, ...params } }),
    getPricing: (showtimeId: number): Promise<AxiosResponse<{ showtimeId: number; basePrice: number; screenType: string; screenMultiplier: number; timeSlot: string; timeMultiplier: number; seatMultipliers: { standard: number; vip: number; couple: number }; prices: { standard: number; vip: number; couple: number } }>> =>
        axiosInstance.get(`/showtimes/${showtimeId}/pricing`),
    create: (data: Partial<Showtime>): Promise<AxiosResponse<Showtime>> =>
        axiosInstance.post('/showtimes', data),
    update: (id: number, data: Partial<Showtime>): Promise<AxiosResponse<Showtime>> =>
        axiosInstance.patch(`/showtimes/${id}`, data),
    delete: (id: number): Promise<AxiosResponse<void>> =>
        axiosInstance.delete(`/showtimes/${id}`),
};

export const screensApi = {
    getAll: (params?: FilterParams): Promise<AxiosResponse<Screen[]>> =>
        axiosInstance.get('/screens', { params }),
    getById: (id: number): Promise<AxiosResponse<Screen>> =>
        axiosInstance.get(`/screens/${id}`),
    getByTheater: (theaterId: number): Promise<AxiosResponse<Screen[]>> =>
        axiosInstance.get('/screens', { params: { theaterId } }),
    create: (data: Partial<Screen>): Promise<AxiosResponse<Screen>> =>
        axiosInstance.post('/screens', data),
    update: (id: number, data: Partial<Screen>): Promise<AxiosResponse<Screen>> =>
        axiosInstance.patch(`/screens/${id}`, data),
    delete: (id: number): Promise<AxiosResponse<void>> =>
        axiosInstance.delete(`/screens/${id}`),
};

export const theatersApi = {
    getAll: (params?: FilterParams): Promise<AxiosResponse<Theater[]>> =>
        axiosInstance.get('/theaters', { params }),
    getById: (id: number): Promise<AxiosResponse<Theater>> =>
        axiosInstance.get(`/theaters/${id}`),
    getByCity: (city: string): Promise<AxiosResponse<Theater[]>> =>
        axiosInstance.get('/theaters', { params: { city } }),
    create: (data: Partial<Theater>): Promise<AxiosResponse<Theater>> =>
        axiosInstance.post('/theaters', data),
    update: (id: number, data: Partial<Theater>): Promise<AxiosResponse<Theater>> =>
        axiosInstance.patch(`/theaters/${id}`, data),
    delete: (id: number): Promise<AxiosResponse<void>> =>
        axiosInstance.delete(`/theaters/${id}`),
};

export const paymentsApi = {
    create: (data: Partial<Payment>): Promise<AxiosResponse<Payment>> =>
        axiosInstance.post('/payments', data),
    getById: (id: number): Promise<AxiosResponse<Payment>> =>
        axiosInstance.get(`/payments/${id}`),
    getByBooking: (bookingId: number): Promise<AxiosResponse<Payment[]>> =>
        axiosInstance.get('/payments', { params: { bookingId } }),
};

export const seatsApi = {
    getByShowtime: (showtimeId: number): Promise<AxiosResponse<SeatsResponse>> =>
        axiosInstance.get(`/seats/showtime/${showtimeId}`),
    getAvailable: (showtimeId: number): Promise<AxiosResponse<Seat[]>> =>
        axiosInstance.get('/seats', { params: { showtimeId, status: 'available' } }),
};
export default {
    movies: moviesApi,
    favorites: favoritesApi,
    promotions: promotionsApi,
    news: newsApi,
    banners: bannersApi,
    theaters: theatersApi,
    screens: screensApi,
    showtimes: showtimesApi,
    bookings: bookingsApi,
    seats: seatsApi,
    auth: authApi,
    payments: paymentsApi,


}
