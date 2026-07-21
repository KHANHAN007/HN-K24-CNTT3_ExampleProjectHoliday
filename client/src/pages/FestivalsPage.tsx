import { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { Button, Spin, message } from 'antd';
import { newsApi, promotionsApi } from '@/services/api/common.api';
import type { News, Promotion } from '@/types';
import '../styles/ContentPages.css';

const FestivalsPage = () => {
    const [news, setNews] = useState<News[]>([]);
    const [promotions, setPromotions] = useState<Promotion[]>([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchData = async () => {
            try {
                setLoading(true);
                const [newsResponse, promotionsResponse] = await Promise.all([
                    newsApi.getAll(),
                    promotionsApi.getActive(),
                ]);
                setNews(newsResponse.data || []);
                setPromotions(promotionsResponse.data || []);
            } catch (error) {
                console.error('Error fetching festival data:', error);
                message.error('Không thể tải dữ liệu liên hoan phim');
            } finally {
                setLoading(false);
            }
        };

        fetchData();
    }, []);

    const eventNews = useMemo(
        () => news.filter(item => (item.category || '').toLowerCase().includes('sự kiện')).slice(0, 6),
        [news]
    );

    if (loading) {
        return <div className="content-loading"><Spin size="large" /></div>;
    }

    return (
        <div className="content-page festivals-page">
            <div className="content-hero">
                <span className="content-kicker">Festival</span>
                <h2>Liên hoan phim</h2>
                <p>Không gian tổng hợp sự kiện, tuần phim và hoạt động đặc biệt tại NCC Cinema.</p>
            </div>

            <div className="festival-feature-grid">
                <section className="content-feature-panel">
                    <span className="content-kicker">Sự kiện nổi bật</span>
                    <h3>Khám phá các tuần phim và hoạt động điện ảnh mới</h3>
                    <p>Theo dõi tin tức sự kiện để cập nhật lịch chiếu đặc biệt, ưu đãi thành viên và các hoạt động cộng đồng.</p>
                    <div className="content-actions">
                        <Link to="/news"><Button type="primary">Xem tin tức</Button></Link>
                        <Link to="/promotions"><Button>Xem khuyến mãi</Button></Link>
                    </div>
                </section>

                <section className="content-feature-panel">
                    <span className="content-kicker">Ưu đãi liên quan</span>
                    <div className="festival-promo-list">
                        {promotions.length > 0 ? (
                            promotions.slice(0, 6).map(promotion => (
                                <Link key={promotion.id} to={`/promotions/${promotion.id}`}>{promotion.title}</Link>
                            ))
                        ) : (
                            <span>Chưa có ưu đãi sự kiện.</span>
                        )}
                    </div>
                </section>
            </div>

            {eventNews.length > 0 && (
                <section className="content-related">
                    <div className="content-section-header">
                        <h2>Tin sự kiện</h2>
                        <Link to="/news">Xem tất cả</Link>
                    </div>
                    <div className="content-grid content-grid-three">
                        {eventNews.map(item => (
                            <article className="news-card" key={item.id}>
                                <Link className="news-cover news-cover-small" to={`/news/${item.slug}`}>
                                    {item.image ? <img src={item.image} alt={item.title} /> : <div className="content-placeholder">NCC</div>}
                                </Link>
                                <div className="news-content">
                                    <h3><Link to={`/news/${item.slug}`}>{item.title}</Link></h3>
                                </div>
                            </article>
                        ))}
                    </div>
                </section>
            )}
        </div>
    );
};

export default FestivalsPage;
