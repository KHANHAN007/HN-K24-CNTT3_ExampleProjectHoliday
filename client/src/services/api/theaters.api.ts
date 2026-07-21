import axiosInstance from '../axios';
import type { AxiosResponse } from 'axios';
import type { Theater, Screen, FilterParams } from '../../types';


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

export const cinemasApi = theatersApi;
