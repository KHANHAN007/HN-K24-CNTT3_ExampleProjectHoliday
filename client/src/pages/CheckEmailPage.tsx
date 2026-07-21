import { useLocation, useNavigate } from 'react-router-dom';
import { Result, Button } from 'antd';
import { MailOutlined } from '@ant-design/icons';

export default function CheckEmailPage() {
    const location = useLocation();
    const navigate = useNavigate();
    const email = location.state?.email || 'email của bạn';

    return (
        <div style={{
            display: 'flex',
            justifyContent: 'center',
            alignItems: 'center',
            minHeight: '80vh',
            padding: '20px',
            background: '#141414'
        }}>
            <Result
                icon={<MailOutlined style={{ color: '#1890ff', fontSize: '72px' }} />}
                title={<span style={{ color: '#fff', fontSize: '24px' }}>Kiểm tra email của bạn!</span>}
                subTitle={
                    <div style={{ color: 'rgba(255,255,255,0.65)', fontSize: '16px', maxWidth: '500px', margin: '0 auto' }}>
                        <p>Chúng tôi đã gửi email xác nhận đến <strong style={{ color: '#1890ff' }}>{email}</strong></p>
                        <p style={{ marginTop: '16px' }}>Vui lòng kiểm tra hộp thư (và cả thư mục spam) để xác nhận tài khoản của bạn.</p>
                        <p style={{ marginTop: '16px', fontSize: '14px', color: 'rgba(255,255,255,0.45)' }}>
                            Link xác nhận sẽ hết hạn sau 24 giờ
                        </p>
                    </div>
                }
                extra={[
                    <Button
                        key="login"
                        type="primary"
                        size="large"
                        onClick={() => navigate('/login')}
                        style={{ minWidth: '150px' }}
                    >
                        Đến trang đăng nhập
                    </Button>,
                    <Button
                        key="home"
                        size="large"
                        onClick={() => navigate('/')}
                        style={{ minWidth: '150px' }}
                    >
                        Về trang chủ
                    </Button>
                ]}
            />
        </div>
    );
}
