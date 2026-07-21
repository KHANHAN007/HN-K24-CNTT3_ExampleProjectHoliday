import { ROUTES } from '@/config';
import { authApi } from '@/services/api';
import { useAuthStore } from '@/store/authStore';
import { RegisterFormValues } from '@/types';
import { Button, DatePicker, Form, Input, message, Radio, Typography } from 'antd';
import React, { useEffect } from 'react'
import { Link, useNavigate, useLocation } from 'react-router-dom';
import dayjs from 'dayjs';
import '../styles/RegisterPage.css';

const { Title, Text } = Typography;

function RegisterPage() {
    const navigate = useNavigate();
    const location = useLocation();
    const [form] = Form.useForm();
    const [loading, setLoading] = React.useState(false);
    const [showSplash, setShowSplash] = React.useState(true);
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
        // Splash screen animation: logo hiện lên 2s rồi ẩn đi
        const timer = setTimeout(() => {
            setShowSplash(false);
        }, 2000);
        return () => clearTimeout(timer);
    }, []);

    const handleRegister = async (values: RegisterFormValues) => {
        try {
            setLoading(true);
            const response = await authApi.register({
                email: values.email,
                password: values.password,
                firstName: values.firstName,
                lastName: values.lastName,
                phone: values.phone,
                dateOfBirth: values.dateOfBirth.format('YYYY-MM-DD'),
                gender: values.gender,
                role: 'user',
                membershipLevel: 'bronze',
                points: 0,
                status: 'active',
            });

            // Redirect to check email page
            navigate('/check-email', {
                state: { email: values.email },
                replace: true
            });
        } catch (error: any) {
            console.error('Register error:', error);
            const errorMessage = error.response?.data?.error || error.response?.data?.message || 'Đăng ký thất bại. Vui lòng thử lại.';

            // If error is about duplicate email, show it under email field
            if (errorMessage.includes('Email này đã được đăng ký') || errorMessage.includes('email')) {
                form.setFields([
                    {
                        name: 'email',
                        errors: [errorMessage],
                    },
                ]);
            } else {
                message.error(errorMessage);
            }
        } finally {
            setLoading(false);
        }
    };
    return (
        <div className="register-container">
            {showSplash && (
                <div className="splash-screen">
                    <img src="https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/upscalemedia-transformed.png" alt="Logo" className='splash-logo' />
                </div>
            )}
            <div className="register-form-section" style={{ opacity: showSplash ? 0 : 1, transition: 'opacity 0.5s ease-in' }}>
                <img src="https://assets.nflxext.com/ffe/siteui/vlv3/29b665f6-0a62-4745-b9c2-f617fb7eadc6/web/VN-vi-20251208-TRIFECTA-perspective_67536d38-6500-4285-ba98-5a16ea321fd5_large.jpg" alt="" />
                <img src="https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/line.png" alt="" />
                <div className='introduction'>
                    <img src="https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/upscalemedia-transformed.png" alt="" />
                    <h2>Welcome to NCC Cinema</h2>
                    <p>Experience the magic of movies with us. Join now to explore a world of entertainment, exclusive offers, and unforgettable cinematic moments!</p>
                </div>
                <div className="register-form-wrapper">
                    <div className="register-header">
                        <Title level={3} style={{
                            color: '#fff', marginBottom: 5, background: "linear-gradient(244deg, #fe6969 0%, #e30713 100%)",
                            WebkitBackgroundClip: "text",
                            WebkitTextFillColor: "transparent",
                        }}>BẮT ĐẦU NGAY</Title>
                        <Title level={1} style={{ color: '#fff', marginBottom: 10, fontSize: '48px' }}>Tạo tài khoản mới<span style={{
                            background: "linear-gradient(244deg, #fe6969 0%, #e30713 100%)",
                            WebkitBackgroundClip: "text",
                            WebkitTextFillColor: "transparent",
                        }}  >.</span></Title>
                        <Text style={{ color: 'rgba(255,255,255,0.6)' }}>Đã có tài khoản? </Text>
                        <Link to={ROUTES.LOGIN} style={{ color: '#f0d25c' }}>Đăng nhập</Link>
                    </div>

                    <Form
                        form={form}
                        name="register"
                        onFinish={handleRegister}
                        layout="vertical"
                        size="large"
                        scrollToFirstError
                        requiredMark={false}
                        labelCol={{ style: { paddingBottom: 0, marginBottom: 0 } }}

                    >
                        <div className="form-row">
                            <Form.Item
                                name="firstName"
                                label="First name"
                                rules={[
                                    { required: true, message: 'Vui lòng nhập tên!' },
                                ]}
                                style={{ flex: 1, marginRight: 10 }}
                            >
                                <Input placeholder="Michal" />
                            </Form.Item>

                            <Form.Item
                                name="lastName"
                                label="Last name"
                                rules={[
                                    { required: true, message: 'Vui lòng nhập họ!' },
                                ]}
                                style={{ flex: 1 }}
                            >
                                <Input placeholder="Masiak" />
                            </Form.Item>
                        </div>

                        <Form.Item
                            name="email"
                            label="Email"
                            rules={[
                                { required: true, message: 'Vui lòng nhập email!' },
                                { type: 'email', message: 'Email không hợp lệ!' },
                            ]}
                        >
                            <Input placeholder="email@example.com" />
                        </Form.Item>

                        <div className="form-row">
                            <Form.Item
                                name="phone"
                                label="Số điện thoại"
                                rules={[
                                    { required: true, message: 'Vui lòng nhập số điện thoại!' },
                                    { pattern: /^[0-9]{10}$/, message: 'Số điện thoại không hợp lệ!' },
                                ]}
                                style={{ flex: 1, marginRight: 10 }}
                            >
                                <Input placeholder="0987654321" />
                            </Form.Item>

                            <Form.Item
                                name="dateOfBirth"
                                label="Ngày sinh"
                                rules={[{ required: true, message: 'Vui lòng chọn ngày sinh!' }]}
                                style={{ flex: 1 }}
                            >
                                <DatePicker
                                    style={{ width: '100%' }}
                                    placeholder="Chọn ngày sinh"
                                    format="DD/MM/YYYY"
                                    disabledDate={(current) => current && current > dayjs().endOf('day')}
                                />
                            </Form.Item>
                        </div>

                        <div className="form-row">
                            <Form.Item
                                name="password"
                                label="Mật khẩu"
                                rules={[
                                    { required: true, message: 'Vui lòng nhập mật khẩu!' },
                                    { min: 6, message: 'Mật khẩu phải có ít nhất 6 ký tự!' },
                                ]}
                                hasFeedback
                                style={{ flex: 1, marginRight: 10 }}
                            >
                                <Input.Password placeholder="Mật khẩu" />
                            </Form.Item>

                            <Form.Item
                                name="confirmPassword"
                                label="Xác nhận mật khẩu"
                                dependencies={['password']}
                                hasFeedback
                                rules={[
                                    { required: true, message: 'Vui lòng xác nhận mật khẩu!' },
                                    ({ getFieldValue }) => ({
                                        validator(_, value) {
                                            if (!value || getFieldValue('password') === value) {
                                                return Promise.resolve();
                                            }
                                            return Promise.reject(new Error('Mật khẩu không khớp!'));
                                        },
                                    }),
                                ]}
                                style={{ flex: 1 }}
                            >
                                <Input.Password placeholder="Xác nhận mật khẩu" />
                            </Form.Item>
                        </div>

                        <Form.Item
                            name="gender"
                            label="Giới tính"
                            rules={[{ required: true, message: 'Vui lòng chọn giới tính!' }]}
                        >
                            <Radio.Group>
                                <Radio value="male">Nam</Radio>
                                <Radio value="female">Nữ</Radio>
                                <Radio value="other">Khác</Radio>
                            </Radio.Group>
                        </Form.Item>

                        <div className="form-actions">
                            <Button className="btn-secondary" size="large">
                                Change method
                            </Button>
                            <Button
                                type="primary"
                                htmlType="submit"
                                loading={loading}
                                size="large"
                                className="btn-primary"
                            >
                                Create account
                            </Button>
                        </div>
                    </Form>
                </div>
            </div>
        </div>
    )
}

export default RegisterPage
