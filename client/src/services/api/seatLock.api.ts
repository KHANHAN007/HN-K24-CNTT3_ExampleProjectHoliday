import { LockSeatsRequest, LockSeatsResponse, SeatStatusResponse } from '@/types';
import axiosInstance from '../axios';
import type { AxiosResponse } from 'axios';

export const seatsApi = {
    // Get booked seats for a showtime
    getBookedSeats: (showtimeId: number): Promise<AxiosResponse<string[]>> =>
        axiosInstance.get(`/showtimes/${showtimeId}/booked-seats`),

    // Get seat status (locked + booked)
    getSeatStatus: (showtimeId: number): Promise<AxiosResponse<SeatStatusResponse>> =>
        axiosInstance.get('/seats/status', { params: { showtimeId } }),

    // Lock seats temporarily
    lockSeats: (data: LockSeatsRequest): Promise<AxiosResponse<LockSeatsResponse>> =>
        axiosInstance.post('/seats/lock', data),

    // Unlock seats
    unlockSeats: (data: {
        showtimeId: number;
        seatIds?: string[];
        userSession: string;
    }): Promise<AxiosResponse<{ success: boolean; unlockedSeats?: string[]; message?: string }>> =>
        axiosInstance.post('/seats/unlock', data),
};

// Legacy export for backward compatibility
export const seatLockApi = seatsApi;

export const generateSessionId = (): string => {
    const stored = sessionStorage.getItem('booking_session_id');
    if (stored) return stored;

    const sessionId = `session_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`;
    sessionStorage.setItem('booking_session_id', sessionId);
    return sessionId;
};

export const clearSessionId = (): void => {
    sessionStorage.removeItem('booking_session_id');
};