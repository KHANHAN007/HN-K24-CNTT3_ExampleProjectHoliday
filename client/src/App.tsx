import { QueryClient, QueryClientProvider } from 'react-query'
import viVN from 'antd/locale/vi_VN';
import { ConfigProvider, Spin, theme } from 'antd';
import { THEME_CONFIG, STORAGE_KEYS } from '@config';
import { BrowserRouter, Route, Routes } from 'react-router-dom';
import { Suspense, useEffect } from 'react';
import HomePage from './pages/HomePage';
import LoginPage from './pages/LoginPage';
import UserLayout from './components/Layout/UserLayout';
import { PaymentPage, PaymentSuccessPage, RegisterPage } from './routes';
import MoviesPage from './pages/MoviesPage';
import MovieDetailPage from './pages/MovieDetailPage';
import NewsPage from './pages/NewsPage';
import PromotionsPage from './pages/PromotionsPage';
import TicketPricePage from './pages/TicketPricePage';
import FestivalsPage from './pages/FestivalsPage';
import CinemasPage from './pages/CinemasPage';
import ProfilePage from './pages/ProfilePage';
import FavoritesPage from './pages/FavoritesPage';
import VerifyEmailPage from './pages/VerifyEmailPage';
import CheckEmailPage from './pages/CheckEmailPage';
import ScrollToTop from './components/Layout/ScrollToTop';
import { AdminRoute, PrivateRoute } from './components/Auth/ProtectedRoute';
import AdminLayout from './components/Admin/AdminLayout';
import AdminDashboardPage from './pages/admin/AdminDashboardPage';
import AdminResourcePage from './pages/admin/AdminResourcePage';
import AdminBookingDetailPage from './pages/admin/AdminBookingDetailPage';

const queryClient = new QueryClient({
    defaultOptions: {
        queries: {
            refetchOnWindowFocus: false,
            retry: 1,
            staleTime: 5 * 60 * 1000,
        },
    },
});
const PageLoader = () => (
    <div style={{
        display: 'flex',
        justifyContent: 'center',
        alignItems: 'center',
        minHeight: '400px'
    }}>
        <Spin size="large" />
    </div>
);
function App() {
    // Fix: Sync token from persisted store to localStorage
    useEffect(() => {
        const authToken = localStorage.getItem(STORAGE_KEYS.AUTH_TOKEN);
        if (!authToken) {
            const userInfo = localStorage.getItem(STORAGE_KEYS.USER_INFO);
            if (userInfo) {
                try {
                    const parsed = JSON.parse(userInfo);
                    if (parsed.state && parsed.state.token) {
                        localStorage.setItem(STORAGE_KEYS.AUTH_TOKEN, parsed.state.token);
                        console.log('Token synced from persisted store');
                    }
                } catch (e) {
                    console.error('Failed to sync token:', e);
                }
            }
        }
    }, []);

    return (
        <div>
            <QueryClientProvider client={queryClient}>
                <ConfigProvider
                    locale={viVN}
                    theme={{
                        algorithm: theme.darkAlgorithm,
                        token: {
                            colorPrimary: THEME_CONFIG.PRIMARY_COLOR,
                            colorSuccess: THEME_CONFIG.SUCCESS_COLOR,
                            colorWarning: THEME_CONFIG.WARNING_COLOR,
                            colorError: THEME_CONFIG.ERROR_COLOR,
                            colorInfo: THEME_CONFIG.INFO_COLOR,
                            borderRadius: 8,
                            fontFamily: "'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif",
                        },
                    }}>
                    <BrowserRouter>
                        <ScrollToTop />
                        <Suspense fallback={<PageLoader />}>
                            <Routes>
                                {/* Auth routes - no header/footer */}
                                <Route path="/login" element={<LoginPage />} />
                                <Route path="/register" element={<RegisterPage />} />
                                <Route path="/verify-email" element={<VerifyEmailPage />} />
                                <Route path="/check-email" element={<CheckEmailPage />} />

                                <Route
                                    path="/admin"
                                    element={
                                        <AdminRoute>
                                            <AdminLayout />
                                        </AdminRoute>
                                    }
                                >
                                    <Route index element={<AdminDashboardPage />} />
                                    <Route path="dashboard" element={<AdminDashboardPage />} />
                                    <Route path="bookings/:id" element={<AdminBookingDetailPage />} />
                                    <Route path=":resource" element={<AdminResourcePage />} />
                                </Route>

                                {/* Main routes - with header/footer */}
                                <Route path="/" element={<UserLayout />}>
                                    <Route index element={<HomePage />} />
                                    <Route path="movies" element={<MoviesPage />} />
                                    <Route path="movies/:id" element={<MovieDetailPage />} />
                                    <Route path="cinemas" element={<CinemasPage />} />
                                    <Route path="news" element={<NewsPage />} />
                                    <Route path="news/:slug" element={<NewsPage />} />
                                    <Route path="promotions" element={<PromotionsPage />} />
                                    <Route path="promotions/:id" element={<PromotionsPage />} />
                                    <Route path="ticket-price" element={<TicketPricePage />} />
                                    <Route path="festivals" element={<FestivalsPage />} />
                                    <Route
                                        path="favorites"
                                        element={
                                            <PrivateRoute>
                                                <FavoritesPage />
                                            </PrivateRoute>
                                        }
                                    />
                                    <Route
                                        path="profile"
                                        element={
                                            <PrivateRoute>
                                                <ProfilePage />
                                            </PrivateRoute>
                                        }
                                    />
                                    <Route
                                        path="my-bookings"
                                        element={
                                            <PrivateRoute>
                                                <ProfilePage />
                                            </PrivateRoute>
                                        }
                                    />
                                    <Route
                                        path="my-bookings/:bookingId"
                                        element={
                                            <PrivateRoute>
                                                <ProfilePage />
                                            </PrivateRoute>
                                        }
                                    />

                                    {/* Payment routes - with navbar */}
                                    <Route
                                        path="payment"
                                        element={
                                            <PrivateRoute>
                                                <PaymentPage />
                                            </PrivateRoute>
                                        }
                                    />
                                    <Route
                                        path="payment/success"
                                        element={
                                            <PrivateRoute>
                                                <PaymentSuccessPage />
                                            </PrivateRoute>
                                        }
                                    />
                                    <Route path="payment/vnpay-callback" element={<PaymentSuccessPage />} />
                                </Route>
                            </Routes>
                        </Suspense>
                    </BrowserRouter>
                </ConfigProvider>
            </QueryClientProvider>
        </div>
    )
}

export default App
