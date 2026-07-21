import { Layout, Button, Dropdown, Avatar, Input, MenuProps } from 'antd';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import {
  HomeOutlined,
  VideoCameraOutlined,
  ShopOutlined,
  CalendarOutlined,
  GiftOutlined,
  ReadOutlined,
  UserOutlined,
  LogoutOutlined,
  HeartOutlined,
} from '@ant-design/icons';
import { useAuthStore } from '@routes/stores';
import { APP_CONFIG, ROUTES } from '@config';
import '../../styles/Header.css';
import { useState, useEffect } from 'react';

const { Header: AntHeader } = Layout;
const { Search } = Input;

const Header = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const { user, isAuthenticated, logout } = useAuthStore();
  const [scrolled, setScrolled] = useState(false);
  const isHomePage = location.pathname === '/';
  const isAuthPage = location.pathname === '/login' || location.pathname === '/register';
  const shouldReduceOpacity = !isHomePage && !isAuthPage;

  useEffect(() => {
    const handleScroll = () => {
      const isScrolled = window.scrollY > 50;
      if (isScrolled !== scrolled) {
        setScrolled(isScrolled);
      }
    };

    window.addEventListener('scroll', handleScroll);
    return () => window.removeEventListener('scroll', handleScroll);
  }, [scrolled]);

  const menuItems = [
    {
      key: 'home',
      label: 'Trang chủ',
      path: ROUTES.HOME,
    },
    {
      key: 'movies',
      label: 'Lịch chiếu',
      path: ROUTES.MOVIES,
    },
    {
      key: 'cinemas',
      label: 'Rạp chiếu',
      path: ROUTES.CINEMAS,
    },
    {
      key: 'news',
      label: 'Tin tức',
      path: ROUTES.NEWS,
    },
    {
      key: 'promotions',
      label: 'Khuyến mãi',
      path: ROUTES.PROMOTIONS,
    },
    {
      key: 'ticket-price',
      label: 'Giá vé',
      path: ROUTES.TICKET_PRICE,
    },
    {
      key: 'festivals',
      label: 'Liên hoan phim',
      path: ROUTES.FESTIVALS,
    },
  ];

  const getSelectedKey = () => {
    const path = location.pathname;
    if (path === ROUTES.HOME) return 'home';
    if (path.startsWith(ROUTES.MOVIES)) return 'movies';
    if (path.startsWith(ROUTES.CINEMAS)) return 'cinemas';
    if (path.startsWith(ROUTES.NEWS)) return 'news';
    if (path.startsWith(ROUTES.PROMOTIONS)) return 'promotions';
    if (path === ROUTES.TICKET_PRICE) return 'ticket-price';
    if (path === ROUTES.FESTIVALS) return 'festivals';
    return '';
  };

  const userMenuItems: MenuProps['items'] = isAuthenticated()
    ? [
      {
        key: 'profile',
        icon: <UserOutlined />,
        label: 'Tài khoản',
        onClick: () => navigate(ROUTES.PROFILE),
      },
      {
        key: 'bookings',
        icon: <CalendarOutlined />,
        label: 'Vé của tôi',
        onClick: () => navigate(ROUTES.MY_BOOKINGS),
      },
      {
        key: 'favorites',
        icon: <HeartOutlined />,
        label: 'Phim yêu thích',
        onClick: () => navigate(ROUTES.FAVORITES),
      },
      {
        type: 'divider' as const,
      },
      {
        key: 'logout',
        icon: <LogoutOutlined />,
        label: 'Đăng xuất',
        onClick: logout,
      },
    ]
    : [
      {
        key: 'login',
        label: 'Đăng nhập',
        onClick: () => navigate(ROUTES.LOGIN),
      },
      {
        key: 'register',
        label: 'Đăng ký',
        onClick: () => navigate(ROUTES.REGISTER),
      },
    ];


  return (
    <AntHeader className={`app-header ${isHomePage && !scrolled ? '' : 'scrolled'} ${shouldReduceOpacity ? 'reduced-opacity' : ''}`}>
      <div className="header-container">
        <div className='header-container-box1'>
          <div className="header-logo">
            <Link to={ROUTES.HOME}>
              <img src="https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/3bfa50f9594a9d600eb60b8e26da9c6265136074.png" alt="" width={60} />
            </Link>
          </div>

          <nav className="header-menu" aria-label="Điều hướng chính">
            {menuItems.map(item => (
              <Link
                key={item.key}
                to={item.path}
                className={`header-menu-link${getSelectedKey() === item.key ? ' active' : ''}`}
              >
                {item.label}
              </Link>
            ))}
          </nav>
        </div>

        <div className="header-actions">
          {isAuthenticated() ? (
            <Dropdown menu={{ items: userMenuItems }} placement="bottomRight">
              <div className="user-avatar">
                <Avatar icon={<UserOutlined />} src={user?.avatar}>
                  {user?.firstName?.charAt(0)}
                </Avatar>
                <span className="user-name">{user?.firstName} {user?.lastName}</span>
              </div>
            </Dropdown>
          ) : (
            <div className="auth-buttons">
              <Button type="default" onClick={() => navigate(ROUTES.LOGIN)}>
                Đăng nhập
              </Button>
              <Button type="primary" onClick={() => navigate(ROUTES.REGISTER)}>
                Đăng ký
              </Button>
            </div>
          )}
        </div>
      </div>
    </AntHeader>
  );
};

export default Header;
