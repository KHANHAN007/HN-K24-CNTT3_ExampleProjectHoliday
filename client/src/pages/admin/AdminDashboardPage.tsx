import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Spin, message } from 'antd';
import axiosInstance from '@/services/axios';
import { bookingsApi } from '@/services/api/bookings.api';
import { moviesApi } from '@/services/api/movies.api';
import type { Booking, Movie } from '@/types';

type Stats = {
    totalUsers: number;
    totalMovies: number;
    totalBookings: number;
    totalRevenue: number;
    activeShowtimes: number;
};

const currency = (value?: number) => Number(value || 0).toLocaleString('vi-VN') + ' ₫';

const AdminDashboardPage = () => {
    const [stats, setStats] = useState<Stats | null>(null);
    const [bookings, setBookings] = useState<Booking[]>([]);
    const [movies, setMovies] = useState<Movie[]>([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchData = async () => {
            try {
                setLoading(true);
                const [statsRes, bookingsRes, moviesRes] = await Promise.all([
                    axiosInstance.get<Stats>('/admin/stats'),
                    bookingsApi.getAll(),
                    moviesApi.getAll(),
                ]);
                setStats(statsRes.data);
                setBookings((bookingsRes.data || []).slice(0, 6));
                setMovies((moviesRes.data || []).slice(0, 6));
            } catch (error) {
                console.error('Error loading admin dashboard:', error);
                message.error('Không thể tải dashboard admin');
            } finally {
                setLoading(false);
            }
        };

        fetchData();
    }, []);

    if (loading) {
        return <div className="admin-empty-state"><Spin size="large" /></div>;
    }

    return (
        <div className="admin-page admin-dashboard">
            <div className="dashboard-hero">
                <div>
                    <span className="admin-eyebrow">Cinema Operations</span>
                    <h2 className="dashboard-title">Tổng quan hệ thống</h2>
                    <p className="admin-page-subtitle">Theo dõi phim, đặt vé, doanh thu và hoạt động gần đây trong một bảng điều khiển thống nhất.</p>
                </div>
                <div className="dashboard-quick-actions">
                    <Link className="btn btn-light" to="/admin/movies">Quản lý phim</Link>
                    <Link className="btn btn-outline-light" to="/admin/showtimes">Suất chiếu</Link>
                </div>
            </div>

            <div className="admin-stats-grid">
                <div className="stats-card stats-card-red"><div className="stat-icon movies">▣</div><div className="stat-label">Tổng phim</div><div className="stat-value">{stats?.totalMovies || 0}</div><div className="stat-hint">Kho nội dung</div></div>
                <div className="stats-card stats-card-blue"><div className="stat-icon bookings">✓</div><div className="stat-label">Tổng đặt vé</div><div className="stat-value">{stats?.totalBookings || 0}</div><div className="stat-hint">Giao dịch vé</div></div>
                <div className="stats-card stats-card-green"><div className="stat-icon revenue">$</div><div className="stat-label">Doanh thu</div><div className="stat-value">{currency(stats?.totalRevenue)}</div><div className="stat-hint">Thanh toán hoàn tất</div></div>
                <div className="stats-card stats-card-gold"><div className="stat-icon users">◎</div><div className="stat-label">Người dùng</div><div className="stat-value">{stats?.totalUsers || 0}</div><div className="stat-hint">Tài khoản hệ thống</div></div>
            </div>

            <div className="admin-dashboard-tables">
                <div className="dashboard-card">
                    <div className="admin-card-head">
                        <div><span className="admin-eyebrow">Activity</span><div className="admin-card-title">Đặt vé gần đây</div></div>
                        <Link className="btn btn-sm btn-outline-secondary" to="/admin/bookings">Xem tất cả</Link>
                    </div>
                    <div className="admin-card-body overflow-auto">
                        <table className="table table-hover admin-table">
                            <thead><tr><th>Mã</th><th>Ghế</th><th>Tổng tiền</th><th>Trạng thái</th></tr></thead>
                            <tbody>
                                {bookings.length === 0 && <tr><td colSpan={4} className="admin-empty-state">Chưa có booking</td></tr>}
                                {bookings.map(booking => (
                                    <tr key={booking.id}>
                                        <td>{booking.bookingCode}</td>
                                        <td>{(booking.seatIds || booking.seats || []).join(', ')}</td>
                                        <td>{currency(booking.totalPrice)}</td>
                                        <td><span className="ant-tag tag-gold">{booking.bookingStatus}</span></td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                </div>

                <div className="dashboard-card">
                    <div className="admin-card-head">
                        <div><span className="admin-eyebrow">Content</span><div className="admin-card-title">Phim phổ biến</div></div>
                    </div>
                    <div className="admin-card-body overflow-auto">
                        <table className="table table-hover admin-table">
                            <thead><tr><th>Phim</th><th>Thời lượng</th><th>Lượt xem</th><th>Trạng thái</th></tr></thead>
                            <tbody>
                                {movies.length === 0 && <tr><td colSpan={4} className="admin-empty-state">Chưa có phim</td></tr>}
                                {movies.map(movie => (
                                    <tr key={movie.id}>
                                        <td>{movie.title}</td>
                                        <td>{movie.duration || 0} phút</td>
                                        <td>{movie.views || 0}</td>
                                        <td><span className={`ant-tag ${movie.status === 'now-showing' ? 'tag-green' : 'tag-gold'}`}>{movie.status}</span></td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default AdminDashboardPage;
