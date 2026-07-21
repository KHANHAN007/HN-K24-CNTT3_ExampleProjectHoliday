import axiosInstance from '../axios';
import type { AxiosResponse } from 'axios';
import type { Booking, FilterParams } from '../../types';

export const bookingsApi = {
    getAll: (params?: FilterParams): Promise<AxiosResponse<Booking[]>> =>
        axiosInstance.get('/bookings', { params }),

    getById: (id: number): Promise<AxiosResponse<Booking>> =>
        axiosInstance.get(`/bookings/${id}`),

    getByUser: (userId: number): Promise<AxiosResponse<Booking[]>> =>
        axiosInstance.get('/bookings', { params: { userId } }),

    validate: (data: {
        showtimeId: number;
        seatIds: string[]
    }): Promise<AxiosResponse<{
        valid: boolean;
        message: string;
        availableSeats?: number;
        unavailableSeats?: string[]
    }>> =>
        axiosInstance.post('/bookings/validate', data),

    create: (data: Partial<Booking>): Promise<AxiosResponse<Booking>> =>
        axiosInstance.post('/bookings', data),

    update: (id: number, data: Partial<Booking>): Promise<AxiosResponse<Booking>> =>
        axiosInstance.patch(`/bookings/${id}`, data),

    cancel: (id: number): Promise<AxiosResponse<Booking>> =>
        axiosInstance.patch(`/bookings/${id}`, { bookingStatus: 'cancelled' }),

    markAsUsed: (id: number): Promise<AxiosResponse<Booking>> =>
        axiosInstance.patch(`/bookings/${id}`, { isUsed: true }),

    cancelWithRefund: (id: number): Promise<AxiosResponse<{
        success: boolean;
        message: string;
        refundAmount: number;
    }>> =>
        axiosInstance.post(`/bookings/${id}/cancel`),

    getStatistics: (params?: {
        startDate?: string;
        endDate?: string;
    }): Promise<AxiosResponse<{
        bookingsByStatus: Array<{ booking_status: string; count: number; revenue: number }>;
        bookingsByPayment: Array<{ payment_status: string; count: number; amount: number }>;
        topMovies: Array<{ id: number; title: string; posterUrl: string; totalBookings: number; revenue: number }>;
        dateRange: { startDate?: string; endDate?: string };
    }>> =>
        axiosInstance.get('/bookings/statistics', { params }),
};
