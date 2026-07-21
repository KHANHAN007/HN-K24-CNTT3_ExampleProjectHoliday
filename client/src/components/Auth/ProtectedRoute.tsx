import { useState, useEffect } from 'react';
import { Navigate, useNavigate } from 'react-router-dom';
import { useAuthStore } from '@routes/stores';
import { ROUTES } from '@config';
import LoginRequiredModal from './LoginRequiredModal';

interface PrivateRouteProps {
    children: React.ReactNode;
}

export const PrivateRoute = ({ children }: PrivateRouteProps) => {
    const navigate = useNavigate();
    const { token, isAuthenticated, user } = useAuthStore();
    const [showModal, setShowModal] = useState(false);

    useEffect(() => {
        if (!isAuthenticated() || !token) {
            setShowModal(true);
        }
    }, [isAuthenticated, token]);

    const handleCloseModal = () => {
        setShowModal(false);
        // Navigate to home after closing modal
        setTimeout(() => {
            navigate(ROUTES.HOME);
        }, 300);
    };

    if (!isAuthenticated() || !token) {
        return (
            <>
                <LoginRequiredModal open={showModal} onClose={handleCloseModal} />
                <Navigate to={ROUTES.HOME} replace />
            </>
        );
    }

    if (user?.role === 'admin') {
        return <Navigate to="/admin/dashboard" replace />;
    }

    return <>{children}</>;
};

interface AdminRouteProps {
    children: React.ReactNode;
}

export const AdminRoute = ({ children }: AdminRouteProps) => {
    const { user, isAuthenticated } = useAuthStore();

    if (!isAuthenticated()) {
        return <Navigate to={ROUTES.LOGIN} replace />;
    }

    if (user?.role !== 'admin') {
        return <Navigate to={ROUTES.HOME} replace />;
    }

    return <>{children}</>;
};
