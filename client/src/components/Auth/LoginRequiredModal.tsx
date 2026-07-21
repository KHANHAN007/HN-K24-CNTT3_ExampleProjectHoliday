import { Modal, Button } from 'antd';
import { LockOutlined, UserOutlined } from '@ant-design/icons';
import { useNavigate, useLocation } from 'react-router-dom';
import { ROUTES } from '@config';
import './LoginRequiredModal.css';

interface LoginRequiredModalProps {
    open: boolean;
    onClose: () => void;
}

const LoginRequiredModal = ({ open, onClose }: LoginRequiredModalProps) => {
    const navigate = useNavigate();
    const location = useLocation();

    const handleLogin = () => {
        onClose();
        navigate(ROUTES.LOGIN, { state: { returnUrl: location.pathname + location.search } });
    };

    const handleRegister = () => {
        onClose();
        navigate(ROUTES.REGISTER, { state: { returnUrl: location.pathname + location.search } });
    };

    return (
        <Modal
            open={open}
            onCancel={onClose}
            footer={null}
            centered
            width={500}
            className="login-required-modal"
            closable={true}
        >
            <div className="login-required-content">
                <div className="login-required-icon">
                    <LockOutlined />
                </div>

                <h2 className="login-required-title">
                    Yêu cầu đăng nhập
                </h2>

                <p className="login-required-message">
                    Bạn cần đăng nhập để đặt vé xem phim.
                    Đăng nhập ngay để tiếp tục đặt vé và trải nghiệm dịch vụ tốt nhất!
                </p>

                <div className="login-required-actions">
                    <Button
                        type="primary"
                        size="large"
                        icon={<UserOutlined />}
                        onClick={handleLogin}
                        className="login-btn"
                    >
                        Đăng nhập
                    </Button>

                    <Button
                        size="large"
                        onClick={handleRegister}
                        className="register-btn"
                    >
                        Đăng ký tài khoản
                    </Button>
                </div>

                <div className="login-required-note">
                    <p>Chưa có tài khoản? Đăng ký ngay để nhận ưu đãi đặc biệt!</p>
                </div>
            </div>
        </Modal>
    );
};

export default LoginRequiredModal;
