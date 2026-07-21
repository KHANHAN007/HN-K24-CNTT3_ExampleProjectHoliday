import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Descriptions, Empty, Spin, Table, Tag, message } from 'antd';
import axiosInstance from '@/services/axios';
import { bookingsApi } from '@/services/api/bookings.api';
import type { Booking, User } from '@/types';
import '../styles/ContentPages.css';
import '../styles/ProfilePage.css';

const currency = (value?: number) => Number(value || 0).toLocaleString('vi-VN') + ' đ';

const formatDate = (value?: string, withTime = false) => {
    if (!value) return 'Chưa cập nhật';
    return new Intl.DateTimeFormat('vi-VN', {
        day: '2-digit',
        month: '2-digit',
        year: 'numeric',
        ...(withTime ? { hour: '2-digit', minute: '2-digit' } : {}),
    }).format(new Date(value));
};

const genderText = (gender?: string) => {
    if (gender === 'male') return 'Nam';
    if (gender === 'female') return 'Nữ';
    return 'Khác';
};

const bookingStatusTag = (status?: string) => {
    if (status === 'confirmed') return <Tag color="green">Đã thanh toán</Tag>;
    if (status === 'cancelled') return <Tag color="red">Đã hủy</Tag>;
    if (status === 'pending') return <Tag color="gold">Chờ thanh toán</Tag>;
    return <Tag>{status || 'Không rõ'}</Tag>;
};

const ProfilePage = () => {
    const { bookingId } = useParams();
    const [user, setUser] = useState<User | null>(null);
    const [bookings, setBookings] = useState<Booking[]>([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchProfile = async () => {
            try {
                setLoading(true);
                const [profileResponse, bookingsResponse] = await Promise.all([
                    axiosInstance.get<User>('/users/profile'),
                    bookingsApi.getAll(),
                ]);
                setUser(profileResponse.data);
                setBookings(bookingsResponse.data || []);
            } catch (error) {
                console.error('Error fetching profile:', error);
                message.error('Không thể tải thông tin tài khoản');
            } finally {
                setLoading(false);
            }
        };

        fetchProfile();
    }, []);

    const selectedBooking = bookingId
        ? bookings.find(booking => String(booking.id) === bookingId)
        : undefined;

    if (loading) {
        return <div className="content-loading"><Spin size="large" /></div>;
    }

    if (!user) {
        return <div className="content-page"><Empty description="Vui lòng đăng nhập để xem tài khoản" /></div>;
    }

    if (bookingId) {
        if (!selectedBooking) {
            return <div className="content-page"><Empty description="Không tìm thấy vé" /></div>;
        }

        return (
            <div className="content-page payment-success-page">
                <div className="ticket-actions">
                    <Link to="/my-bookings"><Button>← Quay lại lịch sử vé</Button></Link>
                    {selectedBooking.bookingStatus === 'confirmed' && (
                        <Button onClick={() => bookingsApi.cancel(selectedBooking.id).then(() => window.location.reload())}>Hủy vé</Button>
                    )}
                </div>

                <section className="digital-ticket-card">
                    <div className="ticket-header">
                        <h2>CINEMA BOOKING</h2>
                        {bookingStatusTag(selectedBooking.bookingStatus)}
                    </div>
                    <div className="ticket-details">
                        <div><strong>Người đặt:</strong><span>{user.firstName ? `${user.firstName} ${user.lastName || ''}` : (user as any).fullName || user.email}</span></div>
                        <div><strong>Email:</strong><span>{user.email}</span></div>
                        <div><strong>Mã đặt vé:</strong><span className="booking-code">{selectedBooking.bookingCode}</span></div>
                        <div><strong>Ngày đặt:</strong><span>{formatDate(selectedBooking.bookingDate, true)}</span></div>
                        <div><strong>Phim:</strong><span>{selectedBooking.movieTitle || 'NCC Cinema'}</span></div>
                        <div><strong>Ngày chiếu:</strong><span>{formatDate(selectedBooking.showDate)}</span></div>
                        <div><strong>Giờ chiếu:</strong><span>{selectedBooking.showTime?.slice(0, 5) || '-'}</span></div>
                        <div><strong>Rạp:</strong><span>{selectedBooking.theaterName || '-'}</span></div>
                        <div><strong>Phòng chiếu:</strong><span>{selectedBooking.screenName || '-'}</span></div>
                        <div><strong>Ghế:</strong><span>{(selectedBooking.seatIds || selectedBooking.seats || []).join(', ')}</span></div>
                        <div><strong>Phương thức thanh toán:</strong><span>{selectedBooking.paymentMethod || 'Chưa cập nhật'}</span></div>
                        <div><strong>Trạng thái thanh toán:</strong><span>{selectedBooking.paymentStatus}</span></div>
                        <div className="total-price"><strong>Tổng tiền:</strong><span>{currency(selectedBooking.totalPrice)}</span></div>
                    </div>
                </section>
            </div>
        );
    }

    const displayName = user.firstName ? `${user.firstName} ${user.lastName || ''}` : (user as any).fullName || user.email;

    return (
        <div className="content-page profile-page">
            <div className="profile-container">
                <section className="profile-header-card ant-card">
                    <div className="ant-card-body profile-header">
                        {user.avatar ? (
                            <img src={user.avatar} alt={displayName} className="profile-avatar" />
                        ) : (
                            <div className="profile-avatar profile-avatar-fallback">{displayName.charAt(0)}</div>
                        )}
                        <div className="profile-info">
                            <h2>{displayName}</h2>
                            <div className="profile-meta">
                                <span>{user.email}</span>
                                <span>{user.phone || 'Chưa cập nhật số điện thoại'}</span>
                                <div className="profile-tags">
                                    <Tag color="gold">{String(user.membershipLevel || 'bronze').toUpperCase()}</Tag>
                                    <Tag color="gold">{user.points || 0} điểm</Tag>
                                </div>
                            </div>
                        </div>
                    </div>
                </section>

                <section className="profile-content-card ant-card">
                    <div className="ant-card-body">
                        <h3>Thông tin cá nhân</h3>
                        <Descriptions bordered column={{ xs: 1, sm: 1, md: 2 }}>
                            <Descriptions.Item label="Họ và tên">{displayName}</Descriptions.Item>
                            <Descriptions.Item label="Email">{user.email}</Descriptions.Item>
                            <Descriptions.Item label="Số điện thoại">{user.phone || 'Chưa cập nhật'}</Descriptions.Item>
                            <Descriptions.Item label="Ngày sinh">{formatDate(user.dateOfBirth)}</Descriptions.Item>
                            <Descriptions.Item label="Giới tính">{genderText(user.gender)}</Descriptions.Item>
                            <Descriptions.Item label="Hạng thành viên"><Tag color="gold">{String(user.membershipLevel || 'bronze').toUpperCase()}</Tag></Descriptions.Item>
                            <Descriptions.Item label="Điểm tích lũy">{user.points || 0} điểm</Descriptions.Item>
                        </Descriptions>
                    </div>
                </section>

                <section className="profile-content-card ant-card">
                    <div className="ant-card-body">
                        <h3>Lịch sử đặt vé</h3>
                        <Table
                            rowKey="id"
                            dataSource={bookings}
                            pagination={false}
                            locale={{ emptyText: 'Chưa có vé' }}
                            scroll={{ x: 760 }}
                            columns={[
                                { title: 'Mã đặt vé', dataIndex: 'bookingCode', render: value => <strong>{value}</strong> },
                                { title: 'Phim', dataIndex: 'movieTitle', render: value => value || 'NCC Cinema' },
                                { title: 'Ngày đặt', dataIndex: 'bookingDate', render: value => formatDate(value, true) },
                                { title: 'Ghế', dataIndex: 'seatIds', render: value => (value || []).join(', ') },
                                { title: 'Tổng tiền', dataIndex: 'totalPrice', render: value => <span className="profile-price">{currency(value)}</span> },
                                { title: 'Trạng thái', dataIndex: 'bookingStatus', render: bookingStatusTag },
                                { title: '', render: (_, record) => <Link to={`/my-bookings/${record.id}`}><Button>Chi tiết</Button></Link> },
                            ]}
                        />
                    </div>
                </section>
            </div>
        </div>
    );
};

export default ProfilePage;
