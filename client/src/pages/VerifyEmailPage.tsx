import { useEffect, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { Result, Spin } from 'antd';
import { CheckCircleOutlined, CloseCircleOutlined, LoadingOutlined } from '@ant-design/icons';
import axios from '../services/axios';

export default function VerifyEmailPage() {
    const [searchParams] = useSearchParams();
    const navigate = useNavigate();
    const [status, setStatus] = useState<'loading' | 'success' | 'error'>('loading');
    const [message, setMessage] = useState('');

    useEffect(() => {
        const token = searchParams.get('token');

        if (!token) {
            setStatus('error');
            setMessage('Token xác nhận không hợp lệ');
            return;
        }

        verifyEmail(token);
    }, [searchParams]);

    const verifyEmail = async (token: string) => {
        try {
            const response = await axios.get(`/auth/verify-email?token=${token}`);

            if (response.data.success) {
                setStatus('success');
                setMessage(response.data.message);

                setTimeout(() => {
                    navigate('/login');
                }, 3000);
            } else {
                setStatus('error');
                setMessage(response.data.error || 'Xác nhận email thất bại');
            }
        } catch (error: any) {
            setStatus('error');
            setMessage(error.response?.data?.error || 'Đã xảy ra lỗi khi xác nhận email');
        }
    };

    if (status === 'loading') {
        return (
            <div style={{
                display: 'flex',
                justifyContent: 'center',
                alignItems: 'center',
                minHeight: '80vh',
                flexDirection: 'column',
                gap: '20px',
                background: '#141414'
            }}>
                <Spin indicator={<LoadingOutlined style={{ fontSize: 48, color: '#fff' }} spin />} />
                <p style={{ fontSize: '16px', color: '#fff' }}>Đang xác nhận email...</p>
            </div>
        );
    }

    if (status === 'success') {
        return (
            <div style={{ padding: '40px 20px', minHeight: '80vh', background: '#141414', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                <Result
                    icon={<CheckCircleOutlined style={{ color: '#52c41a' }} />}
                    status="success"
                    title={<span style={{ color: '#fff' }}>Xác nhận email thành công!</span>}
                    subTitle={<span style={{ color: 'rgba(255,255,255,0.65)' }}>{message}</span>}
                    extra={
                        <p style={{ color: 'rgba(255,255,255,0.45)' }}>
                            Bạn sẽ được chuyển đến trang đăng nhập trong giây lát...
                        </p>
                    }
                />
            </div>
        );
    }

    return (
        <div style={{ padding: '40px 20px', minHeight: '80vh', background: '#141414', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
            <Result
                icon={<CloseCircleOutlined style={{ color: '#ff4d4f' }} />}
                status="error"
                title={<span style={{ color: '#fff' }}>Xác nhận email thất bại</span>}
                subTitle={<span style={{ color: 'rgba(255,255,255,0.65)' }}>{message}</span>}
                extra={
                    <div style={{ marginTop: '20px' }}>
                        <a
                            href="/register"
                            style={{
                                color: '#1890ff',
                                textDecoration: 'underline',
                                cursor: 'pointer'
                            }}
                        >
                            Đăng ký lại
                        </a>
                        {' hoặc '}
                        <a
                            href="/login"
                            style={{
                                color: '#1890ff',
                                textDecoration: 'underline',
                                cursor: 'pointer'
                            }}
                        >
                            Đăng nhập
                        </a>
                    </div>
                }
            />
        </div>
    );
}
