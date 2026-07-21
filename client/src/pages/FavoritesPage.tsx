import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Button, Col, Empty, Row, Spin, message } from 'antd';
import { MovieCard } from '@routes/components';
import { favoritesApi } from '@/services/api';
import type { Movie } from '@/types';
import '../styles/ContentPages.css';
import '../styles/MoviesPage.css';

const FavoritesPage = () => {
    const [movies, setMovies] = useState<Movie[]>([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchFavorites = async () => {
            try {
                setLoading(true);
                const response = await favoritesApi.getMovies();
                setMovies(response.data || []);
            } catch (error) {
                console.error('Error fetching favorite movies:', error);
                message.error('Không thể tải phim yêu thích');
            } finally {
                setLoading(false);
            }
        };

        fetchFavorites();
    }, []);

    if (loading) {
        return <div className="content-loading"><Spin size="large" /></div>;
    }

    return (
        <div className="movies-page favorites-page">
            <section className="movies-hero">
                <div>
                    <span className="movies-kicker">NCC Cinema</span>
                    <h1>Phim yêu thích</h1>
                    <p>Danh sách phim bạn đã lưu để xem thông tin và đặt vé nhanh hơn.</p>
                </div>
                <div className="movies-hero-actions">
                    <Link className="movies-hero-link movies-hero-link-primary" to="/movies">Khám phá phim</Link>
                </div>
            </section>

            {movies.length === 0 ? (
                <section className="favorite-empty-state">
                    <Empty
                        description="Chưa có phim yêu thích"
                    >
                        <p>Hãy bấm biểu tượng trái tim ở trang chủ, danh sách phim hoặc chi tiết phim để lưu phim vào đây.</p>
                        <Link to="/movies"><Button type="primary">Khám phá phim</Button></Link>
                    </Empty>
                </section>
            ) : (
                <Row gutter={[24, 24]} className="movies-grid">
                    {movies.map(movie => (
                        <Col xs={24} sm={12} md={8} lg={6} key={movie.id}>
                            <MovieCard movie={movie} />
                        </Col>
                    ))}
                </Row>
            )}
        </div>
    );
};

export default FavoritesPage;
