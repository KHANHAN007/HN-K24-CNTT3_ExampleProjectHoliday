import React, { useEffect, useState } from 'react';
import { Card, Button, Space, Divider, Tag, Spin, message } from 'antd';
import {
    DownloadOutlined,
    QrcodeOutlined,
    EnvironmentOutlined,
    ClockCircleOutlined,
    CalendarOutlined,
    CheckCircleOutlined,
} from '@ant-design/icons';
import dayjs from 'dayjs';
import { ticketApi } from '@services/api/ticket.api';
import '../../styles/TicketDisplay.css';
import { TicketData } from '@/types';

interface TicketDisplayProps {
    bookingId: number;
    compact?: boolean;
}

const TicketDisplay: React.FC<TicketDisplayProps> = ({ bookingId, compact = false }) => {
    const [ticket, setTicket] = useState<TicketData | null>(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        fetchTicket();
    }, [bookingId]);

    const fetchTicket = async () => {
        try {
            setLoading(true);
            const response = await ticketApi.getTicket(bookingId);
            setTicket(response.data);
        } catch (error) {
            console.error('Failed to fetch ticket:', error);
            message.error('Không thể tải thông tin vé');
        } finally {
            setLoading(false);
        }
    };

    const handleDownload = () => {
        if (!ticket) return;

        // Create a printable version
        const printWindow = window.open('', '_blank');
        if (!printWindow) return;

        const ticketElement = document.getElementById('digital-ticket');
        if (!ticketElement) return;

        printWindow.document.write(`
            <html>
                <head>
                    <title>Vé điện tử - ${ticket.bookingCode}</title>
                    <style>
                        body { font-family: Arial, sans-serif; padding: 20px; }
                        .ticket-container { max-width: 600px; margin: 0 auto; }
                        img { max-width: 100%; }
                    </style>
                </head>
                <body>
                    ${ticketElement.innerHTML}
                </body>
            </html>
        `);
        printWindow.document.close();
        printWindow.print();
    };

    if (loading) {
        return (
            <div style={{ textAlign: 'center', padding: 40 }}>
                <Spin size="large" />
            </div>
        );
    }

    if (!ticket) {
        return (
            <Card>
                <p>Không tìm thấy thông tin vé</p>
            </Card>
        );
    }

    if (compact) {
        return (
            <Card className="ticket-compact" hoverable>
                <div className="ticket-compact-content">
                    <img src={ticket.moviePoster} alt={ticket.movieTitle} className="ticket-poster-small" />
                    <div className="ticket-info-compact">
                        <h4>{ticket.movieTitle}</h4>
                        <p><strong>Mã đặt vé:</strong> {ticket.bookingCode}</p>
                        <p>
                            <CalendarOutlined /> {dayjs(ticket.showDate).format('DD/MM/YYYY')} - {ticket.showTime}
                        </p>
                        <p><EnvironmentOutlined /> {ticket.theaterName}</p>
                        <p><strong>Ghế:</strong> {ticket.seats.join(', ')}</p>
                    </div>
                    {ticket.qrCode && (
                        <img src={ticket.qrCode} alt="QR Code" className="qr-code-small" />
                    )}
                </div>
            </Card>
        );
    }

    return (
        <div id="digital-ticket" className="ticket-display">
            <Card className="digital-ticket-card">
                {/* Header */}
                <div className="ticket-header">
                    <div className="ticket-logo">
                        <h2>🎬 CINEMA BOOKING</h2>
                    </div>
                    <Tag color={ticket.bookingStatus === 'confirmed' ? 'green' : 'orange'}>
                        {ticket.bookingStatus === 'confirmed' ? 'Đã xác nhận' : 'Chờ xác nhận'}
                    </Tag>
                </div>

                <Divider />

                {/* Main Content */}
                <div className="ticket-content">
                    <div className="ticket-movie-section">
                        <img
                            src={ticket.moviePoster}
                            alt={ticket.movieTitle}
                            className="ticket-poster"
                        />
                        <div className="ticket-movie-info">
                            <h2 className="movie-title">{ticket.movieTitle}</h2>
                            <Space size="middle">
                                <Tag color="blue">{ticket.movieRating}</Tag>
                                <Tag>{ticket.movieDuration} phút</Tag>
                            </Space>
                        </div>
                    </div>

                    <Divider />

                    {/* Booking Details */}
                    <div className="ticket-details">
                        <div className="detail-row">
                            <span className="detail-label">
                                <strong>Mã đặt vé:</strong>
                            </span>
                            <span className="detail-value booking-code">{ticket.bookingCode}</span>
                        </div>

                        <div className="detail-row">
                            <span className="detail-label">
                                <CalendarOutlined /> <strong>Ngày chiếu:</strong>
                            </span>
                            <span className="detail-value">
                                {dayjs(ticket.showDate).format('dddd, DD/MM/YYYY')}
                            </span>
                        </div>

                        <div className="detail-row">
                            <span className="detail-label">
                                <ClockCircleOutlined /> <strong>Giờ chiếu:</strong>
                            </span>
                            <span className="detail-value">{ticket.showTime}</span>
                        </div>

                        <div className="detail-row">
                            <span className="detail-label">
                                <EnvironmentOutlined /> <strong>Rạp:</strong>
                            </span>
                            <span className="detail-value">{ticket.theaterName}</span>
                        </div>

                        <div className="detail-row">
                            <span className="detail-label">
                                <strong>Địa chỉ:</strong>
                            </span>
                            <span className="detail-value">{ticket.theaterAddress}</span>
                        </div>

                        <div className="detail-row">
                            <span className="detail-label">
                                <strong>Phòng chiếu:</strong>
                            </span>
                            <span className="detail-value">
                                {ticket.screenName} ({ticket.screenType})
                            </span>
                        </div>

                        <div className="detail-row">
                            <span className="detail-label">
                                <strong>Ghế:</strong>
                            </span>
                            <span className="detail-value seats-display">
                                {ticket.seats.map((seat, idx) => (
                                    <Tag key={idx} color="blue">{seat}</Tag>
                                ))}
                            </span>
                        </div>

                        <Divider />

                        <div className="detail-row total-price">
                            <span className="detail-label">
                                <strong>Tổng tiền:</strong>
                            </span>
                            <span className="detail-value price">
                                {ticket.totalPrice.toLocaleString('vi-VN')} đ
                            </span>
                        </div>

                        <div className="detail-row">
                            <span className="detail-label">
                                <CheckCircleOutlined /> <strong>Thanh toán:</strong>
                            </span>
                            <Tag color={ticket.paymentStatus === 'completed' ? 'green' : 'orange'}>
                                {ticket.paymentStatus === 'completed' ? 'Đã thanh toán' : 'Chưa thanh toán'}
                            </Tag>
                        </div>
                    </div>

                    {/* QR Code Section */}
                    {ticket.qrCode && (
                        <div className="ticket-qr-section">
                            <Divider />
                            <div className="qr-code-container">
                                <QrcodeOutlined style={{ fontSize: 24, marginBottom: 8 }} />
                                <p><strong>Vui lòng xuất trình mã QR này tại quầy</strong></p>
                                <img
                                    src={ticket.qrCode}
                                    alt="QR Code"
                                    className="qr-code"
                                />
                                <p className="qr-hint">Quét mã để xác thực vé</p>
                            </div>
                        </div>
                    )}
                </div>

                {/* Footer */}
                <Divider />
                <div className="ticket-footer">
                    <p className="ticket-note">
                        * Vui lòng đến rạp trước giờ chiếu 15 phút
                        <br />
                        * Vé không được hoàn lại sau khi đã thanh toán
                    </p>
                    <Space>
                        <Button
                            icon={<DownloadOutlined />}
                            onClick={handleDownload}
                            type="primary"
                        >
                            Tải vé
                        </Button>
                    </Space>
                </div>
            </Card>
        </div>
    );
};

export default TicketDisplay;
