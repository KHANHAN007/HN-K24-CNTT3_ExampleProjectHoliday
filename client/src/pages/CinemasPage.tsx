import { useEffect, useMemo, useState } from 'react';
import { Empty, Spin, Tag, message } from 'antd';
import { theatersApi } from '@/services/api/theaters.api';
import type { Theater } from '@/types';
import '../styles/CinemasPage.css';

const CinemasPage = () => {
    const [theaters, setTheaters] = useState<Theater[]>([]);
    const [search, setSearch] = useState('');
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchTheaters = async () => {
            try {
                setLoading(true);
                const response = await theatersApi.getAll();
                setTheaters(response.data || []);
            } catch (error) {
                console.error('Error fetching cinemas:', error);
                message.error('Không thể tải hệ thống rạp');
            } finally {
                setLoading(false);
            }
        };

        fetchTheaters();
    }, []);

    const filteredTheaters = useMemo(() => {
        const q = search.trim().toLowerCase();
        if (!q) return theaters;
        return theaters.filter(theater =>
            theater.name.toLowerCase().includes(q) ||
            theater.address.toLowerCase().includes(q) ||
            theater.city.toLowerCase().includes(q)
        );
    }, [theaters, search]);

    if (loading) {
        return <div className="content-loading"><Spin size="large" /></div>;
    }

    return (
        <div className="cinemas-page">
            <div className="cinemas-header">
                <h2>Hệ Thống Rạp Chiếu</h2>
                <p className="cinemas-subtitle">Khám phá {theaters.length} rạp chiếu phim hiện đại trên toàn quốc</p>
                <form className="cinemas-search" onSubmit={event => event.preventDefault()}>
                    <input
                    className="form-control"
                    value={search}
                    onChange={event => setSearch(event.target.value)}
                    placeholder="Tìm kiếm rạp chiếu theo tên, địa điểm..."
                />
                </form>
            </div>

            {filteredTheaters.length === 0 ? (
                <Empty description="Không tìm thấy rạp chiếu" />
            ) : (
                <div className="cinemas-grid">
                    {filteredTheaters.map(theater => (
                        <article className="cinema-card card" key={theater.id}>
                            <div className="cinema-cover">
                                <img src={`https://picsum.photos/seed/${theater.id}/600/300`} alt={theater.name} />
                                {theater.facilities?.includes('IMAX') && <Tag color="gold" className="cinema-badge">✓ IMAX</Tag>}
                            </div>
                            <div className="card-body cinema-info">
                                <h4 className="cinema-name">{theater.name}</h4>
                                <div className="cinema-details">
                                    <div className="detail-item">⌖ <span>{theater.address}</span></div>
                                    <div className="detail-item text-muted">{theater.city}</div>
                                    {theater.phone && <div className="detail-item">☎ <span>{theater.phone}</span></div>}
                                </div>
                                <div className="cinema-facilities">
                                    {theater.facilities?.map(facility => (
                                        <Tag color="blue" key={facility}>{facility}</Tag>
                                    ))}
                                </div>
                                <div className="cinema-screens">Rạp chiếu phim hiện đại</div>
                            </div>
                        </article>
                    ))}
                </div>
            )}
        </div>
    );
};

export default CinemasPage;
