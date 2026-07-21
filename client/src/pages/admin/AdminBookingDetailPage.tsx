import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Descriptions, Spin, Tag, message } from 'antd';
import { bookingsApi } from '@/services/api/bookings.api';
import type { Booking } from '@/types';

const currency = (value?: number) => Number(value || 0).toLocaleString('vi-VN') + ' ₫';
const dateTime = (value?: string) => value ? new Intl.DateTimeFormat('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit' }).format(new Date(value)) : '-';

const AdminBookingDetailPage = () => {
    const { id } = useParams();
    const [booking, setBooking] = useState<Booking | null>(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchBooking = async () => {
            try {
                setLoading(true);
                if (!id) return;
                const response = await bookingsApi.getById(Number(id));
                setBooking(response.data);
            } catch (error) {
                console.error('Error loading booking detail:', error);
                message.error('Không thể tải chi tiết booking');
            } finally {
                setLoading(false);
            }
        };

        fetchBooking();
    }, [id]);

    const markAsUsed = async () => {
        if (!booking) return;
        const response = await bookingsApi.markAsUsed(booking.id);
        setBooking(response.data);
        message.success('Đã xác nhận sử dụng vé');
    };

    if (loading) {
        return <div className="admin-empty-state"><Spin size="large" /></div>;
    }

    if (!booking) {
        return <div className="admin-empty-state">Không tìm thấy booking</div>;
    }

    return (
        <div className="admin-page admin-booking-detail-page">
            <div className="page-header">
                <div>
                    <span className="admin-eyebrow">Booking Detail</span>
                    <h2>Chi tiết đặt vé {booking.bookingCode}</h2>
                    <p className="admin-page-subtitle">Kiểm tra trạng thái thanh toán, ghế, suất chiếu và thông tin vé.</p>
                </div>
                <div className="admin-page-actions">
                    <Link className="btn btn-outline-secondary" to="/admin/bookings">Quay lại</Link>
                    {!booking.isUsed && <Button type="primary" onClick={markAsUsed}>Xác nhận sử dụng</Button>}
                </div>
            </div>

            <div className="admin-card">
                <div className="admin-card-body">
                    <Descriptions bordered column={{ xs: 1, md: 2 }}>
                        <Descriptions.Item label="Mã đặt vé">{booking.bookingCode}</Descriptions.Item>
                        <Descriptions.Item label="User ID">{booking.userId || '-'}</Descriptions.Item>
                        <Descriptions.Item label="Phim">{booking.movieTitle || '-'}</Descriptions.Item>
                        <Descriptions.Item label="Rạp">{booking.theaterName || '-'}</Descriptions.Item>
                        <Descriptions.Item label="Phòng">{booking.screenName || '-'}</Descriptions.Item>
                        <Descriptions.Item label="Suất chiếu">{booking.showDate} {booking.showTime}</Descriptions.Item>
                        <Descriptions.Item label="Ghế">{(booking.seatIds || booking.seats || []).join(', ')}</Descriptions.Item>
                        <Descriptions.Item label="Tổng tiền">{currency(booking.totalPrice)}</Descriptions.Item>
                        <Descriptions.Item label="Thanh toán"><Tag color="gold">{booking.paymentStatus}</Tag></Descriptions.Item>
                        <Descriptions.Item label="Booking"><Tag color="green">{booking.bookingStatus}</Tag></Descriptions.Item>
                        <Descriptions.Item label="Ngày đặt">{dateTime(booking.bookingDate)}</Descriptions.Item>
                        <Descriptions.Item label="Đã sử dụng">{booking.isUsed ? 'Có' : 'Chưa'}</Descriptions.Item>
                    </Descriptions>
                </div>
            </div>
        </div>
    );
};

export default AdminBookingDetailPage;
