import axiosInstance from '../axios';
import type { AxiosResponse } from 'axios';
import type { User } from '../../types';

export const authApi = {

    login: (credentials: { email: string; password: string }): Promise<AxiosResponse<{ user: User; token: string; message: string }>> =>
        axiosInstance.post('/auth/login', credentials),

    register: (data: Partial<User>): Promise<AxiosResponse<{ user: User; token: string; message: string }>> =>
        axiosInstance.post('/auth/register', data),

    logout: (): Promise<AxiosResponse<{ message: string }>> =>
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
