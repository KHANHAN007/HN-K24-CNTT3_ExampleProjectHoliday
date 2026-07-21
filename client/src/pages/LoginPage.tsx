import { Form, Input, Button, Typography, message, Modal } from 'antd';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { useAuthStore } from '@routes/stores';
import { useEffect, useState } from 'react';
import { LoginFormValues } from '@/types';
import { authApi } from '@services/api/auth.api';
import { ROUTES } from '@config';
import '../styles/LoginPage.css';
const { Title, Text } = Typography;

function LoginPage() {
    const navigate = useNavigate();
    const location = useLocation();
    const [form] = Form.useForm();
    const [forgotPasswordForm] = Form.useForm();
    const [loading, setLoading] = useState(false);
    const [isForgotPasswordOpen, setIsForgotPasswordOpen] = useState(false);
    const [showSplash, setShowSplash] = useState(true);
    const { setAuth, isAuthenticated, user } = useAuthStore();

    useEffect(() => {
        if (isAuthenticated()) {
            if (user?.role === 'admin') {
                navigate('/admin/dashboard', { replace: true });
            } else {
                navigate('/', { replace: true });
            }
        }
    }, [isAuthenticated, user, navigate]);

    useEffect(() => {
        // Check if coming from register page
        const fromRegister = location.state?.from === 'register';
        if (fromRegister) {
            setShowSplash(false);
        } else {
            const timer = setTimeout(() => {
                setShowSplash(false);
            }, 2000);
            return () => clearTimeout(timer);
        }
    }, [location.state]);

    const handleLogin = async (value: LoginFormValues) => {
        try {
            setLoading(true);
            const response = await authApi.login({
                email: value.email,
                password: value.password,
            });

            const { user, token } = response.data;
            console.log('Login response - User:', user, 'Token:', token);
            setAuth(user, token);

            // Verify token is stored
            const storedToken = localStorage.getItem('auth_token');
            console.log('Token stored in localStorage:', storedToken);

            message.success('Login successful!');

            // Check if there's a return URL from modal
            const returnUrl = location.state?.returnUrl;

            if (user.role === 'admin') {
                navigate(ROUTES.ADMIN_DASHBOARD);
            } else if (returnUrl) {
                navigate(returnUrl, { replace: true });
            } else {
                navigate(ROUTES.HOME);
            }
        } catch (error: any) {
            console.error('Login error:', error);
            message.error(error.response?.data?.message || 'Login failed. Please try again.');
        } finally {
            setLoading(false);
        }
    };

    const handleForgotPassword = async (values: any) => {
        try {
            message.success('Password reset link sent to your email!');
            setIsForgotPasswordOpen(false);
            forgotPasswordForm.resetFields();
        } catch (error) {
            message.error('Failed to send reset link');
        }
    };

    return (
        <div className="login-container">
            {showSplash && (
                <div className="splash-screen">
                    <img src="https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/upscalemedia-transformed.png" alt="Logo" className='splash-logo' />
                </div>
            )}
            <div className="login-form-section" style={{ opacity: showSplash ? 0 : 1, transition: 'opacity 0.5s ease-in' }}>
                <img src="https://assets.nflxext.com/ffe/siteui/vlv3/29b665f6-0a62-4745-b9c2-f617fb7eadc6/web/VN-vi-20251208-TRIFECTA-perspective_67536d38-6500-4285-ba98-5a16ea321fd5_large.jpg" alt="" />
                <img src="https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/line.png" alt="" />
                <div className='introduction'>
                    <img src="https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/upscalemedia-transformed.png" alt="" />
                    <h2>Chào mừng trở lại NCC Cinema</h2>
                    <p>Đăng nhập để tiếp tục đặt vé, khám phá phim mới và nhận ưu đãi dành riêng cho thành viên.</p>
                </div>
                <div className="login-form-wrapper">
                    <div className="login-header">
                        <Title level={3} style={{
                            color: '#fff', marginBottom: 5, background: "linear-gradient(244deg, #fe6969 0%, #e30713 100%)",
                            WebkitBackgroundClip: "text",
                            WebkitTextFillColor: "transparent",
                        }}>CHÀO MỪNG TRỞ LẠI</Title>
                        <Title level={1} style={{ color: '#fff', marginBottom: 10, fontSize: '48px' }}>Đăng nhập tài khoản<span style={{
                            background: "linear-gradient(244deg, #fe6969 0%, #e30713 100%)",
                            WebkitBackgroundClip: "text",
                            WebkitTextFillColor: "transparent",
                        }}  >.</span></Title>
                        <Text style={{ color: 'rgba(255,255,255,0.6)' }}>Chưa có tài khoản? </Text>
                        <Link to={ROUTES.REGISTER} state={{ from: 'login' }} style={{ color: '#f0d25c' }}>Đăng ký</Link>
                    </div>

                    <Form
                        form={form}
                        name="login"
                        onFinish={handleLogin}
                        layout="vertical"
                        size="large"
                        requiredMark={false}
                        labelCol={{ style: { paddingBottom: 0, marginBottom: 0 } }}
                    >
                        <Form.Item
                            name="email"
                            label="Email"
                            rules={[
                                { required: true, message: 'Please enter your email!' },
                                { type: 'email', message: 'Invalid email format!' },
                            ]}
                        >
                            <Input placeholder="email@example.com" />
                        </Form.Item>

                        <Form.Item
                            name="password"
                            label="Password"
                            rules={[
                                { required: true, message: 'Please enter your password!' },
                            ]}
                        >
                            <Input.Password placeholder="Enter your password" />
                        </Form.Item>

                        <div className="forgot-password-section">
                            <Button
                                type="link"
                                className="forgot-password-btn"
                                onClick={() => setIsForgotPasswordOpen(true)}
                            >
                                Forgot Password?
                            </Button>
                        </div>

                        <div className="form-actions">
                            <Button className="btn-secondary" size="large">
                                Need Help?
                            </Button>
                            <Button
                                type="primary"
                                htmlType="submit"
                                loading={loading}
                                size="large"
                                className="btn-primary"
                            >
                                Login
                            </Button>
                        </div>
                    </Form>
                </div>
            </div>

            {/* Forgot Password Modal */}
            <Modal
                title="Forgot Password"
                open={isForgotPasswordOpen}
                onCancel={() => setIsForgotPasswordOpen(false)}
                footer={null}
                className="forgot-password-modal"
            >
                <Form
                    form={forgotPasswordForm}
                    onFinish={handleForgotPassword}
                    layout="vertical"
                >
                    <Form.Item
                        label="Email"
                        name="email"
                        rules={[
                            { required: true, message: 'Please enter your email!' },
                            { type: 'email', message: 'Invalid email format!' }
                        ]}
                    >
                        <Input placeholder="Enter your email" />
                    </Form.Item>

                    <Form.Item
                        label="New Password"
                        name="newPassword"
                        rules={[
                            { required: true, message: 'Please enter new password!' },
                            { min: 6, message: 'Password must be at least 6 characters!' }
                        ]}
                    >
                        <Input.Password placeholder="Enter new password" />
                    </Form.Item>

                    <Form.Item>
                        <Button type="primary" htmlType="submit" block>
                            Update Password
                        </Button>
                    </Form.Item>
                </Form>
            </Modal>
        </div>
    )
}

export default LoginPage
