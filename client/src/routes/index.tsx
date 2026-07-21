import { lazy } from 'react';

export const HomePage = lazy(() => import('@pages/HomePage'));
export const LoginPage = lazy(() => import('@pages/LoginPage'));
export const RegisterPage = lazy(() => import('@pages/RegisterPage'));
export const PaymentPage = lazy(() => import('@pages/PaymentPage'));
export const PaymentSuccessPage = lazy(() => import('@pages/PaymentSuccessPage'));

export const ROUTE_PATHS = {
    HOME: '/',
    MOVIES: '/movies',
    CINEMAS: '/cinemas',
    NEWS: '/news',
    MOVIE_DETAIL: '/movie/:id',
    BOOKING: '/booking/:showtimeId',
    PAYMENT: '/payment',
    PAYMENT_SUCCESS: '/payment/success',
    VNPAY_CALLBACK: '/payment/vnpay-callback',
    LOGIN: '/login',
    REGISTER: '/register',
    PROFILE: '/profile',
    ADMIN_DASHBOARD: '/admin/dashboard',
    ADMIN_BANNERS: '/admin/banners',
    ADMIN_MOVIES: '/admin/movies',
    ADMIN_THEATERS: '/admin/theaters',
    ADMIN_SHOWTIMES: '/admin/showtimes',
    ADMIN_REPORTS: '/admin/reports',
    ADMIN_GENRES: '/admin/genres',
    ADMIN_SCREENS: '/admin/screens',
    ADMIN_USERS: '/admin/users',
    ADMIN_NEWS: '/admin/news',
    ADMIN_PROMOTIONS: '/admin/promotions',
    ADMIN_BOOKINGS: '/admin/bookings',
} as const;

export const routeConfig = [
    {
        path: ROUTE_PATHS.HOME,
        component: HomePage,
        index: true,
    },

    {
        path: ROUTE_PATHS.LOGIN,
        component: LoginPage,
    },
    {
        path: ROUTE_PATHS.REGISTER,
        component: RegisterPage,
    },
    {
        path: ROUTE_PATHS.PAYMENT,
        component: PaymentPage,
        protected: true,
    },
    {
        path: ROUTE_PATHS.PAYMENT_SUCCESS,
        component: PaymentSuccessPage,
        protected: true,
    },
    {
        path: ROUTE_PATHS.VNPAY_CALLBACK,
        component: PaymentSuccessPage,
    },
];

export const getMovieDetailPath = (id: number | string): string =>
    ROUTE_PATHS.MOVIE_DETAIL.replace(':id', String(id));

export const getBookingPath = (showtimeId: number | string): string =>
    ROUTE_PATHS.BOOKING.replace(':showtimeId', String(showtimeId));

export const getPaymentPath = (): string => ROUTE_PATHS.PAYMENT;

export const getPaymentSuccessPath = (): string => ROUTE_PATHS.PAYMENT_SUCCESS;
