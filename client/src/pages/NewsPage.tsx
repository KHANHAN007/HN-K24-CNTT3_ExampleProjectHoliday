import { useEffect, useMemo, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Empty, Spin, Tag, message } from 'antd';
import { newsApi } from '@/services/api/common.api';
import type { News } from '@/types';
import '../styles/ContentPages.css';
import '../styles/NewsPage.css';

const formatDate = (value?: string, withTime = false) => {
    if (!value) return 'NCC Cinema';
    return new Intl.DateTimeFormat('vi-VN', {
        day: '2-digit',
        month: '2-digit',
        year: 'numeric',
        ...(withTime ? { hour: '2-digit', minute: '2-digit' } : {}),
    }).format(new Date(value));
};

const NewsPage = () => {
    const { slug } = useParams();
    const [news, setNews] = useState<News[]>([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchNews = async () => {
            try {
                setLoading(true);
                const response = await newsApi.getAll();
                setNews(response.data || []);
            } catch (error) {
                console.error('Error fetching news:', error);
                message.error('Không thể tải tin tức');
            } finally {
                setLoading(false);
            }
        };

        fetchNews();
    }, []);

    const selectedNews = useMemo(
        () => (slug ? news.find(item => item.slug === slug) : undefined),
        [news, slug]
    );

    if (loading) {
        return <div className="content-loading"><Spin size="large" /></div>;
    }

    if (slug) {
        if (!selectedNews) {
            return <div className="content-page"><Empty description="Không tìm thấy tin tức" /></div>;
        }

        const relatedNews = news.filter(item => item.id !== selectedNews.id).slice(0, 3);

        return (
            <article className="content-page news-detail-page">
                <Link className="content-back-link" to="/news">← Quay lại tin tức</Link>
                <header className="news-detail-hero">
                    <span className="content-kicker">{selectedNews.category || 'Tin tức'}</span>
                    <h1>{selectedNews.title}</h1>
                    <div className="news-meta news-detail-meta">
                        <span>{selectedNews.author || 'NCC Cinema'}</span>
                        <span>{formatDate(selectedNews.publishDate, true)}</span>
                        <span>{selectedNews.views || 0} lượt xem</span>
                    </div>
                </header>

                {selectedNews.image && (
                    <img className="news-detail-image" src={selectedNews.image} alt={selectedNews.title} />
                )}

                <section className="news-detail-body">
                    {selectedNews.summary && <p className="news-detail-summary">{selectedNews.summary}</p>}
                    <div className="news-detail-content">{selectedNews.content}</div>
                </section>

                {relatedNews.length > 0 && (
                    <section className="content-related">
                        <div className="content-section-header">
                            <h2>Tin liên quan</h2>
                            <Link to="/news">Xem tất cả</Link>
                        </div>
                        <div className="content-grid content-grid-three">
                            {relatedNews.map(item => (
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
            </article>
        );
    }

    return (
        <div className="content-page news-page">
            <div className="news-header content-hero">
                <h2>Tin tức & sự kiện</h2>
                <p className="news-subtitle">Cập nhật phim mới, hậu trường, sự kiện rạp và thông tin điện ảnh nổi bật.</p>
            </div>

            {news.length === 0 ? (
                <div className="content-empty">Chưa có tin tức được xuất bản.</div>
            ) : (
                <div className="content-grid">
                    {news.map(item => (
                        <article className="news-card" key={item.id}>
                            <Link className="news-cover" to={`/news/${item.slug}`}>
                                {item.image ? <img src={item.image} alt={item.title} /> : <div className="content-placeholder">NCC</div>}
                                <Tag color="red" className="news-category">{item.category || 'Tin tức'}</Tag>
                            </Link>
                            <div className="news-content">
                                <h3><Link to={`/news/${item.slug}`}>{item.title}</Link></h3>
                                <p>{item.summary || item.content}</p>
                                <div className="news-meta">
                                    <span>{formatDate(item.publishDate)}</span>
                                    <span>{item.views || 0} lượt xem</span>
                                </div>
                            </div>
                        </article>
                    ))}
                </div>
            )}
        </div>
    );
};

export default NewsPage;
