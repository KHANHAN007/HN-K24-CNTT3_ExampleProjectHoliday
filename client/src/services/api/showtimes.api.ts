import axiosInstance from '../axios';
import type { AxiosResponse } from 'axios';
import type { Showtime, FilterParams } from '../../types';

export interface PricingResponse {
    showtimeId: number;
    basePrice: number;
    screenType: string;
    screenMultiplier: number;
    timeSlot: string;
    timeMultiplier: number;
    seatMultipliers: {
        standard: number;
        vip: number;
        couple: number;
    };
    prices: {
        standard: number;
        vip: number;
        couple: number;
    };
}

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

    getPricing: (showtimeId: number): Promise<AxiosResponse<PricingResponse>> =>
        axiosInstance.get(`/showtimes/${showtimeId}/pricing`),

    create: (data: Partial<Showtime>): Promise<AxiosResponse<Showtime>> =>
        axiosInstance.post('/showtimes', data),

    update: (id: number, data: Partial<Showtime>): Promise<AxiosResponse<Showtime>> =>
        axiosInstance.patch(`/showtimes/${id}`, data),

    delete: (id: number): Promise<AxiosResponse<void>> =>
        axiosInstance.delete(`/showtimes/${id}`),
};
