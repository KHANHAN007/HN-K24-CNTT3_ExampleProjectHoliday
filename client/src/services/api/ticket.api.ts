import { QRCodeResponse, TicketData, VerifyTicketResponse } from '@/types';
import axiosInstance from '../axios';
import type { AxiosResponse } from 'axios';

export const ticketApi = {
    generateQRCode: (bookingId: number): Promise<AxiosResponse<QRCodeResponse>> =>
        axiosInstance.get(`/bookings/${bookingId}/qr`),

    getTicket: (bookingId: number): Promise<AxiosResponse<TicketData>> =>
        axiosInstance.get(`/bookings/${bookingId}/ticket`),

    verifyTicket: (bookingCode: string): Promise<AxiosResponse<VerifyTicketResponse>> =>
        axiosInstance.get(`/tickets/verify/${bookingCode}`),

    useTicket: (bookingCode: string): Promise<AxiosResponse<{ success: boolean; message: string }>> =>
        axiosInstance.post(`/tickets/use/${bookingCode}`),
};


export const downloadTicketImage = (elementId: string, filename: string) => {
    const element = document.getElementById(elementId);
    if (!element) return;

    if (typeof (window as any).html2canvas !== 'undefined') {
        (window as any).html2canvas(element).then((canvas: HTMLCanvasElement) => {
            const link = document.createElement('a');
            link.download = filename;
            link.href = canvas.toDataURL('image/png');
            link.click();
        });
    } else {
        console.error('html2canvas library not loaded');
    }
};
