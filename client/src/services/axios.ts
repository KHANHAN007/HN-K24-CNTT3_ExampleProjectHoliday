import axios, { AxiosError, AxiosInstance, AxiosResponse, InternalAxiosRequestConfig } from "axios";
import { API_CONFIG, STORAGE_KEYS } from "@config";
import { message } from "antd";

const axiosInstance: AxiosInstance = axios.create({
    baseURL: API_CONFIG.BASE_URL,
    timeout: API_CONFIG.TIMEOUT,
    headers: {
        'Content-Type': 'application/json',
    },
});

axiosInstance.interceptors.request.use(
    (config: InternalAxiosRequestConfig) => {
        const token = localStorage.getItem(STORAGE_KEYS.AUTH_TOKEN);
        if (token && config.headers) {
            config.headers.Authorization = 'Bearer ' + token;
        }

        if (import.meta.env.DEV) {
            console.log('Request:', config.method?.toUpperCase(), config.url, config.data);
        }
        return config;
    },
    (error: AxiosError) => {
        console.error('Request error:', error);
        return Promise.reject(error);
    }
)

axiosInstance.interceptors.response.use(
    (response: AxiosResponse) => {
        if (import.meta.env.DEV) {
            console.log('Response:', response.config.url, response.data);
        }
        return response;
    },
    async (error: AxiosError) => {
        const originalRequest = error.config as InternalAxiosRequestConfig & { _retry?: boolean };

        if (import.meta.env.DEV) {
            console.error('Response error:', error.response?.status, error.response?.data, error.message);
        }

        if (error.response?.status === 401 && !originalRequest._retry) {
            originalRequest._retry = true;

            localStorage.removeItem(STORAGE_KEYS.AUTH_TOKEN);
            localStorage.removeItem(STORAGE_KEYS.USER_INFO);

            window.location.href = '/login';
            return Promise.reject(error);
        }

        if (error.response?.status === 403) {
            message.error('Bạn không có quyền truy cập tài nguyên này.');
        }

        if (error.response?.status === 404) {
            message.error('Tài nguyên không tồn tại.');
        }

        if (error.response?.status && error.response.status >= 500) {
            message.error("Lỗi server. Vui lòng thử lại sau.");
        }

        if (!error.response) {
            message.error("Không thể kết nối đến server. Vui lòng kiểm tra kết nối mạng.");
        }
        return Promise.reject(error);
    }
)

export { axiosInstance };
export default axiosInstance;