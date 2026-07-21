import { useEffect, useMemo, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Empty, Spin, message } from 'antd';
import { promotionsApi } from '@/services/api/common.api';
import type { Promotion } from '@/types';
import '../styles/ContentPages.css';

const formatDate = (value?: string, withTime = false) => {
    if (!value) return 'Không giới hạn';
    return new Intl.DateTimeFormat('vi-VN', {
        day: '2-digit',
        month: '2-digit',
        year: 'numeric',
        ...(withTime ? { hour: '2-digit', minute: '2-digit' } : {}),
    }).format(new Date(value));
};

const formatDiscount = (promotion: Promotion) => {
    const discountType = String(promotion.discountType);
    if (discountType === 'percentage' || discountType === 'percent') {
        return `Giảm ${promotion.discount || 0}%`;
    }
    if (discountType === 'fixed' || discountType === 'amount') {
        return `Giảm ${Number(promotion.discount || 0).toLocaleString('vi-VN')} đ`;
    }
    return 'Quà tặng';
};

const PromotionsPage = () => {
    const { id } = useParams();
    const [promotions, setPromotions] = useState<Promotion[]>([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchPromotions = async () => {
            try {
                setLoading(true);
                const response = await promotionsApi.getActive();
                setPromotions(response.data || []);
            } catch (error) {
                console.error('Error fetching promotions:', error);
                message.error('Không thể tải khuyến mãi');
            } finally {
                setLoading(false);
            }
        };

        fetchPromotions();
    }, []);

    const selectedPromotion = useMemo(
        () => (id ? promotions.find(item => String(item.id) === id) : undefined),
        [promotions, id]
    );

    if (loading) {
        return <div className="content-loading"><Spin size="large" /></div>;
    }

    if (id) {
        if (!selectedPromotion) {
            return <div className="content-page"><Empty description="Không tìm thấy khuyến mãi" /></div>;
        }

        const relatedPromotions = promotions.filter(item => item.id !== selectedPromotion.id).slice(0, 3);

        return (
            <div className="content-page promotion-detail-page">
                <Link className="content-back-link" to="/promotions">← Quay lại khuyến mãi</Link>
                <section className="promotion-detail-hero">
                    <div className="promotion-detail-copy">
                        <span className="content-kicker">Khuyến mãi</span>
                        <h1>{selectedPromotion.title}</h1>
                        <p>{selectedPromotion.description}</p>
                        <div className="promotion-discount promotion-detail-discount">
                            {formatDiscount(selectedPromotion)}
                        </div>
                    </div>
                    {selectedPromotion.image && <img src={selectedPromotion.image} alt={selectedPromotion.title} />}
                </section>

                <section className="content-detail-grid">
                    <div className="content-detail-card">
                        <span>Thời gian áp dụng</span>
                        <strong>{formatDate(selectedPromotion.validFrom, true)}</strong>
                        <strong>{formatDate(selectedPromotion.validTo, true)}</strong>
                    </div>
                    <div className="content-detail-card content-detail-card-wide">
                        <span>Điều kiện</span>
                        <p>{selectedPromotion.terms || 'Vui lòng kiểm tra chi tiết ưu đãi tại quầy hoặc trong quá trình đặt vé.'}</p>
                    </div>
                </section>

                {relatedPromotions.length > 0 && (
                    <section className="content-related">
                        <div className="content-section-header">
                            <h2>Ưu đãi khác</h2>
                            <Link to="/promotions">Xem tất cả</Link>
                        </div>
                        <div className="content-grid content-grid-three">
                            {relatedPromotions.map(item => (
                                <article className="promotion-card" key={item.id}>
                                    <Link className="promotion-image promotion-image-small" to={`/promotions/${item.id}`}>
                                        {item.image ? <img src={item.image} alt={item.title} /> : <div className="content-placeholder">NCC</div>}
                                    </Link>
                                    <div className="promotion-content">
                                        <h3><Link to={`/promotions/${item.id}`}>{item.title}</Link></h3>
                                    </div>
                                </article>
                            ))}
                        </div>
                    </section>
                )}
            </div>
        );
    }

    return (
        <div className="content-page promotions-page">
            <div className="content-hero">
                <span className="content-kicker">Ưu đãi thành viên</span>
                <h2>Khuyến mãi</h2>
                <p>Những ưu đãi mới nhất cho vé xem phim, combo bắp nước và sự kiện tại NCC Cinema.</p>
            </div>

            {promotions.length === 0 ? (
                <div className="content-empty">Hiện chưa có khuyến mãi đang chạy.</div>
            ) : (
                <div className="content-grid">
                    {promotions.map(promotion => (
                        <article className="promotion-card" key={promotion.id}>
                            <Link className="promotion-image" to={`/promotions/${promotion.id}`}>
                                {promotion.image ? <img src={promotion.image} alt={promotion.title} /> : <div className="content-placeholder">NCC</div>}
                            </Link>
                            <div className="promotion-content">
                                <div className="promotion-discount">{formatDiscount(promotion)}</div>
                                <h3><Link to={`/promotions/${promotion.id}`}>{promotion.title}</Link></h3>
                                <p>{promotion.description || 'Ưu đãi đang được áp dụng tại NCC Cinema.'}</p>
                                <div className="promotion-meta">
                                    <span>{formatDate(promotion.validFrom)}</span>
                                    <span>{formatDate(promotion.validTo)}</span>
                                </div>
                            </div>
                        </article>
                    ))}
                </div>
            )}
        </div>
    );
};

export default PromotionsPage;
