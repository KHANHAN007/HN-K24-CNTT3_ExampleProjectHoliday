import axiosInstance from '../axios';
import type { AxiosResponse } from 'axios';
import type { Screen, FilterParams } from '../../types';

export const screensApi = {
    getAll: (params?: FilterParams): Promise<AxiosResponse<Screen[]>> =>
        axiosInstance.get('/screens', { params }),

    getById: (id: number): Promise<AxiosResponse<Screen>> =>
        axiosInstance.get(`/screens/${id}`),

    create: (data: Partial<Screen>): Promise<AxiosResponse<Screen>> =>
        axiosInstance.post('/screens', data),

    update: (id: number, data: Partial<Screen>): Promise<AxiosResponse<Screen>> =>
        axiosInstance.patch(`/screens/${id}`, data),

    delete: (id: number): Promise<AxiosResponse<void>> =>
        axiosInstance.delete(`/screens/${id}`),
};
