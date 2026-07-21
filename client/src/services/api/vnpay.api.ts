import { VNPayCallbackResponse, VNPayPaymentRequest, VNPayPaymentResponse } from '@/types';
import axiosInstance from '../axios';
import type { AxiosResponse } from 'axios';
import axios from 'axios';

export const vnpayApi = {
    createPayment: (data: VNPayPaymentRequest): Promise<AxiosResponse<VNPayPaymentResponse>> =>
        axiosInstance.post('/payment/vnpay/create', data),

    handleCallback: (queryParams: URLSearchParams): Promise<AxiosResponse<VNPayCallbackResponse>> =>
        axiosInstance.get('/payment/vnpay/callback', { params: queryParams }),
}

export const getUserIpAddress = async (): Promise<string> => {
    try {
        const response = await axios.get('https://api.ipify.org?format=json');
        const data = response.data;
        return data.ip;
    } catch (error) {
        console.error('Failed to get IP address:', error);
        return '127.0.0.1';
    }
};

export const VNPAY_MESSAGES: Record<string, string> = {
    '00': 'Giao dịch thành công',
    '07': 'Trừ tiền thành công. Giao dịch bị nghi ngờ (liên quan tới lừa đảo, giao dịch bất thường).',
    '09': 'Giao dịch không thành công do: Thẻ/Tài khoản của khách hàng chưa đăng ký dịch vụ InternetBanking tại ngân hàng.',
    '10': 'Giao dịch không thành công do: Khách hàng xác thực thông tin thẻ/tài khoản không đúng quá 3 lần',
    '11': 'Giao dịch không thành công do: Đã hết hạn chờ thanh toán. Xin quý khách vui lòng thực hiện lại giao dịch.',
    '12': 'Giao dịch không thành công do: Thẻ/Tài khoản của khách hàng bị khóa.',
    '13': 'Giao dịch không thành công do Quý khách nhập sai mật khẩu xác thực giao dịch (OTP).',
    '24': 'Giao dịch không thành công do: Khách hàng hủy giao dịch',
    '51': 'Giao dịch không thành công do: Tài khoản của quý khách không đủ số dư để thực hiện giao dịch.',
    '65': 'Giao dịch không thành công do: Tài khoản của Quý khách đã vượt quá hạn mức giao dịch trong ngày.',
    '75': 'Ngân hàng thanh toán đang bảo trì.',
    '79': 'Giao dịch không thành công do: KH nhập sai mật khẩu thanh toán quá số lần quy định.',
    '99': 'Các lỗi khác',
};

export const getVNPayMessage = (code: string): string => {
    return VNPAY_MESSAGES[code] || 'Lỗi không xác định';
};