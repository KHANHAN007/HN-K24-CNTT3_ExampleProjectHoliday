import axiosInstance from '../axios';
import type { AxiosResponse } from 'axios';
import type { Movie, FilterParams } from '../../types';

export const moviesApi = {
    getAll: (params?: FilterParams): Promise<AxiosResponse<Movie[]>> =>
        axiosInstance.get('/movies', { params }),

    getById: (id: number): Promise<AxiosResponse<Movie>> =>
        axiosInstance.get(`/movies/${id}`),

    search: (query: string): Promise<AxiosResponse<Movie[]>> =>
        axiosInstance.get('/movies/search', { params: { q: query } }),

    getByTheater: (theaterId: number): Promise<AxiosResponse<Movie[]>> =>
        axiosInstance.get(`/movies/theater/${theaterId}`),

    getNowShowing: (): Promise<AxiosResponse<Movie[]>> =>
        axiosInstance.get('/movies', { params: { status: 'now-showing' } }),

    getComingSoon: (): Promise<AxiosResponse<Movie[]>> =>
        axiosInstance.get('/movies', { params: { status: 'coming-soon' } }),

    create: (data: Partial<Movie>): Promise<AxiosResponse<Movie>> =>
        axiosInstance.post('/movies', data),

    update: (id: number, data: Partial<Movie>): Promise<AxiosResponse<Movie>> =>
        axiosInstance.patch(`/movies/${id}`, data),

    delete: (id: number): Promise<AxiosResponse<void>> =>
        axiosInstance.delete(`/movies/${id}`),
};
