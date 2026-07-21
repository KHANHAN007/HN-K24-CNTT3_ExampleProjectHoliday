import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Spin, message } from 'antd';
import { showtimesApi } from '@/services/api/showtimes.api';
import type { Showtime } from '@/types';
import '../styles/ContentPages.css';

const currency = (value?: number) => Number(value || 0).toLocaleString('vi-VN') + ' đ';

const formatDateTime = (date?: string, time?: string) => {
    if (!date && !time) return '';
    const formattedDate = date
        ? new Intl.DateTimeFormat('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' }).format(new Date(date))
        : '';
    return [formattedDate, time?.slice(0, 5)].filter(Boolean).join(' - ');
};

const TicketPricePage = () => {
    const [showtimes, setShowtimes] = useState<Showtime[]>([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchShowtimes = async () => {
            try {
                setLoading(true);
                const response = await showtimesApi.getAll();
                setShowtimes((response.data || []).slice(0, 8));
            } catch (error) {
                console.error('Error fetching showtimes:', error);
                message.error('Không thể tải dữ liệu giá vé');
            } finally {
                setLoading(false);
            }
        };

        fetchShowtimes();
    }, []);

    const standardPrice = 80000;
    const vipPrice = standardPrice * 1.5;

    if (loading) {
        return <div className="content-loading"><Spin size="large" /></div>;
    }

    return (
        <div className="content-page ticket-price-page">
            <div className="content-hero">
                <span className="content-kicker">Ticket pricing</span>
                <h2>Giá vé</h2>
                <p>Bảng giá tham khảo. Giá thực tế được áp dụng theo từng suất chiếu và loại ghế khi đặt vé.</p>
            </div>

            <section className="ticket-price-grid">
                <div className="ticket-price-card">
                    <span>Ghế thường</span>
                    <strong>{currency(standardPrice)}</strong>
                    <p>Áp dụng cho ghế tiêu chuẩn trong phòng chiếu 2D.</p>
                </div>
                <div className="ticket-price-card ticket-price-card-featured">
                    <span>Ghế VIP</span>
                    <strong>{currency(vipPrice)}</strong>
                    <p>Ghế vị trí đẹp, không gian thoải mái hơn.</p>
                </div>
                <div className="ticket-price-card">
                    <span>Combo / ưu đãi</span>
                    <strong>Tuỳ chương trình</strong>
                    <p>Ưu đãi được hiển thị tại trang khuyến mãi hoặc khi thanh toán.</p>
                </div>
            </section>

            <section className="content-policy-card">
                <div className="content-section-header content-section-header-left">
                    <div>
                        <span className="content-kicker">Lưu ý</span>
                        <h2>Chính sách giá</h2>
                    </div>
                </div>
                <ul>
                    <li>Giá có thể thay đổi theo rạp, định dạng, ngày chiếu và loại ghế.</li>
                    <li>Suất chiếu đặc biệt, sự kiện hoặc phim lễ hội có thể có mức giá riêng.</li>
                    <li>Vui lòng kiểm tra tổng tiền cuối cùng trước khi thanh toán.</li>
                </ul>
            </section>

            {showtimes.length > 0 && (
                <section className="content-related">
                    <div className="content-section-header">
                        <h2>Suất chiếu tham khảo</h2>
                        <Link to="/movies">Đặt vé</Link>
                    </div>
                    <div className="ticket-showtime-list">
                        {showtimes.map(showtime => {
                            const anyShowtime = showtime as Showtime & { price?: number };
                            return (
                                <Link key={showtime.id} to={`/movies/${showtime.movieId}`} className="ticket-showtime-item">
                                    <span>{anyShowtime.movieTitle || `Suất chiếu #${showtime.id}`}</span>
                                    <strong>{currency(anyShowtime.price || standardPrice)}</strong>
                                    <small>{formatDateTime(showtime.date || showtime.showDate, showtime.time || showtime.showTime)}</small>
                                </Link>
                            );
                        })}
                    </div>
                </section>
            )}
        </div>
    );
};

export default TicketPricePage;
