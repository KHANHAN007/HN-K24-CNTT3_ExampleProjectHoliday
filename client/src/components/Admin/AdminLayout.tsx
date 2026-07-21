import { Link, Outlet, useLocation, useNavigate } from 'react-router-dom';
import { Button } from 'antd';
import { useAuthStore } from '@/store/authStore';
import '../../styles/AdminLayout.css';
import '../../styles/AdminDashboard.css';
import '../../styles/AdminMovies.css';
import '../../styles/AdminShowtimes.css';
import '../../styles/AdminReports.css';
import '../../styles/AdminBanners.css';
import '../../styles/admin.css';
import '../../styles/cinema-thymeleaf.css';

const menuItems = [
    { key: 'dashboard', icon: '▦', label: 'Dashboard', path: '/admin/dashboard' },
    { key: 'banners', icon: '▧', label: 'Banners', path: '/admin/banners' },
    { key: 'news', icon: '▨', label: 'News', path: '/admin/news' },
    { key: 'promotions', icon: '%', label: 'Promotions', path: '/admin/promotions' },
    { key: 'ticket-prices', icon: '₫', label: 'Ticket Prices', path: '/admin/ticket-prices' },
    { key: 'movies', icon: '▣', label: 'Movies', path: '/admin/movies' },
    { key: 'genres', icon: '◇', label: 'Genres', path: '/admin/genres' },
    { key: 'theaters', icon: '⌖', label: 'Theaters', path: '/admin/theaters' },
    { key: 'rooms', icon: '▥', label: 'Rooms', path: '/admin/rooms' },
    { key: 'showtimes', icon: '◷', label: 'Showtimes', path: '/admin/showtimes' },
    { key: 'bookings', icon: '☰', label: 'Bookings', path: '/admin/bookings' },
    { key: 'users', icon: '◎', label: 'Users', path: '/admin/users' },
    { key: 'reports', icon: '▤', label: 'Reports', path: '/admin/reports' },
];

const pageTitles: Record<string, string> = {
    dashboard: 'Dashboard',
    banners: 'Quản lý banner',
    news: 'Quản lý tin tức',
    promotions: 'Quản lý khuyến mãi',
    'ticket-prices': 'Quản lý giá vé',
    movies: 'Quản lý phim',
    genres: 'Quản lý thể loại',
    theaters: 'Quản lý rạp',
    rooms: 'Quản lý phòng chiếu',
    showtimes: 'Quản lý suất chiếu',
    bookings: 'Quản lý đặt vé',
    users: 'Quản lý người dùng',
    reports: 'Báo cáo doanh thu',
};

const AdminLayout = () => {
    const location = useLocation();
    const navigate = useNavigate();
    const { user, logout } = useAuthStore();
    const activeKey = menuItems.find(item => location.pathname.startsWith(item.path))?.key || 'dashboard';
    const displayName = user?.firstName ? `${user.firstName} ${user.lastName || ''}` : user?.email || 'Admin';

    const handleLogout = () => {
        logout();
        navigate('/login');
    };

    return (
        <div className="admin-body">
            <div className="admin-layout admin-main-shell">
                <aside className="admin-sider">
                    <div className="admin-logo">
                        <div className="logo-icon">C</div>
                        <div className="logo-text">
                            <h2>Cinema Admin</h2>
                            <span>Studio Console</span>
                        </div>
                    </div>
                    <ul className="ant-menu ant-menu-dark">
                        {menuItems.map(item => (
                            <li key={item.key} className={`ant-menu-item${activeKey === item.key ? ' admin-menu-active ant-menu-item-selected' : ''}`}>
                                <Link to={item.path} className={activeKey === item.key ? 'active' : ''}>
                                    <span className="menu-icon">{item.icon}</span>
                                    <span>{item.label}</span>
                                </Link>
                            </li>
                        ))}
                    </ul>
                </aside>

                <header className="admin-header">
                    <div className="admin-header-content">
                        <div className="admin-header-left">
                            <div>
                                <div className="admin-breadcrumb">Cinema Booking / Admin</div>
                                <h3 className="admin-page-title">{pageTitles[activeKey] || 'Admin Panel'}</h3>
                            </div>
                        </div>
                        <div className="admin-header-right">
                            <div className="admin-profile-chip">
                                <span className="admin-avatar">{displayName.charAt(0).toUpperCase()}</span>
                                <span className="admin-username">{displayName}</span>
                            </div>
                            <Button size="small" onClick={handleLogout}>Đăng xuất</Button>
                        </div>
                    </div>
                </header>

                <main className="admin-content">
                    <div className="admin-content-wrapper">
                        <Outlet />
                    </div>
                </main>
            </div>
        </div>
    );
};

export default AdminLayout;
