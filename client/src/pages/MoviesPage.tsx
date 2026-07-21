import { useEffect, useState } from 'react';
import { Row, Col, Spin, message } from 'antd';
import { Link, useSearchParams } from 'react-router-dom';
import { moviesApi } from '@services/api/movies.api';
import { MovieCard } from '@routes/components';
import { useGenres } from '@/hooks/useGenres';
import type { Movie } from '@/types';
import dayjs from 'dayjs';
import '../styles/MoviesPage.css';

const MoviesPage = () => {
    const [movies, setMovies] = useState<Movie[]>([]);
    const [loading, setLoading] = useState(true);
    const [searchParams, setSearchParams] = useSearchParams();
    const { genres } = useGenres();

    const activeStatus = searchParams.get('status') || 'now-showing';
    const search = searchParams.get('search') || '';
    const selectedGenre = searchParams.get('genreId') || '';
    const selectedDate = searchParams.get('date') || dayjs().format('YYYY-MM-DD');

    useEffect(() => {
        const fetchMovies = async () => {
            try {
                setLoading(true);
                const response = await moviesApi.getAll({
                    status: activeStatus,
                    search: search || undefined,
                    genreId: selectedGenre || undefined,
                });
                setMovies(response.data || []);
            } catch (error) {
                console.error('Error fetching movies:', error);
                message.error('Không thể tải danh sách phim');
            } finally {
                setLoading(false);
            }
        };

        fetchMovies();
    }, [activeStatus, search, selectedGenre]);

    const updateFilters = (next: Record<string, string>) => {
        const params = new URLSearchParams(searchParams);
        Object.entries(next).forEach(([key, value]) => {
            if (value) {
                params.set(key, value);
            } else {
                params.delete(key);
            }
        });
        if (!params.get('status')) {
            params.set('status', 'now-showing');
        }
        setSearchParams(params);
    };

    const handleSubmit = (event: React.FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        const formData = new FormData(event.currentTarget);
        updateFilters({
            search: String(formData.get('search') || ''),
            genreId: String(formData.get('genreId') || ''),
            date: String(formData.get('date') || ''),
        });
    };

    const clearFilters = () => {
        setSearchParams({ status: activeStatus });
    };

    const switchStatus = (status: string) => {
        updateFilters({ status });
    };

    const filteredMovies = movies.filter(movie => {
        if (!search) return true;
        const query = search.toLowerCase();
        return (
            movie.title.toLowerCase().includes(query) ||
            (movie.englishTitle || '').toLowerCase().includes(query) ||
            (movie.director || '').toLowerCase().includes(query) ||
            (movie.cast || []).join(' ').toLowerCase().includes(query)
        );
    });

    return (
        <div className="movies-page">
            <section className="movies-hero">
                <div>
                    <span className="movies-kicker">NCC Cinema</span>
                    <h1>Phim</h1>
                    <p>Khám phá phim đang chiếu, phim sắp chiếu và tìm nhanh theo thể loại yêu thích.</p>
                </div>
                <div className="movies-hero-actions">
                    <Link className="movies-hero-link" to="/ticket-price">Giá vé</Link>
                    <Link className="movies-hero-link movies-hero-link-primary" to="/cinemas">Rạp chiếu</Link>
                </div>
            </section>

            <section className="movies-toolbar">
                <div className="movies-tabs ant-tabs">
                    <div className="ant-tabs-nav">
                        <button
                            type="button"
                            className={`ant-tabs-tab${activeStatus === 'now-showing' ? ' ant-tabs-tab-active' : ''}`}
                            onClick={() => switchStatus('now-showing')}
                        >
                            <span className="ant-tabs-tab-btn">Phim đang chiếu</span>
                        </button>
                        <button
                            type="button"
                            className={`ant-tabs-tab${activeStatus === 'coming-soon' ? ' ant-tabs-tab-active' : ''}`}
                            onClick={() => switchStatus('coming-soon')}
                        >
                            <span className="ant-tabs-tab-btn">Phim sắp chiếu</span>
                        </button>
                    </div>
                </div>

                <form className="movies-filters" onSubmit={handleSubmit}>
                    <div className="movies-filter-field movies-filter-search">
                        <label>Tìm kiếm</label>
                        <input
                            className="ant-input movies-search-input"
                            name="search"
                            defaultValue={search}
                            placeholder="Tên phim, đạo diễn, diễn viên..."
                        />
                    </div>
                    <div className="movies-filter-field">
                        <label>Thể loại</label>
                        <select className="ant-select movies-genre-select" name="genreId" defaultValue={selectedGenre}>
                            <option value="">Tất cả thể loại</option>
                            {genres.map(genre => (
                                <option key={genre.id} value={genre.id}>{genre.name}</option>
                            ))}
                        </select>
                    </div>
                    <div className="movies-filter-field">
                        <label>Ngày</label>
                        <input className="ant-input movies-date-input" name="date" type="date" defaultValue={selectedDate} />
                    </div>
                    <div className="movies-filter-actions">
                        <button className="ant-btn ant-btn-primary" type="submit">Tìm</button>
                        <button className="ant-btn movies-clear-btn" type="button" onClick={clearFilters}>Xóa lọc</button>
                    </div>
                </form>
            </section>

            <section className="movies-results">
                <div className="movies-results-header">
                    <div>
                        <span className="movies-kicker">{activeStatus === 'coming-soon' ? 'Coming soon' : 'Now showing'}</span>
                        <h2>{activeStatus === 'coming-soon' ? 'Phim sắp chiếu' : 'Phim đang chiếu'}</h2>
                    </div>
                    <span className="movies-count">{filteredMovies.length} phim</span>
                </div>

                {loading ? (
                    <div className="loading-container">
                        <Spin size="large" />
                    </div>
                ) : filteredMovies.length === 0 ? (
                    <div className="movies-empty-state">
                        <div className="movies-empty-icon">⌕</div>
                        <h3>Không tìm thấy phim</h3>
                        <p>Thử đổi từ khóa, thể loại hoặc chuyển sang danh sách phim khác.</p>
                    </div>
                ) : (
                    <Row gutter={[24, 24]} className="movies-grid">
                        {filteredMovies.map(movie => (
                            <Col xs={12} md={8} xl={6} key={movie.id} className="movies-grid-item">
                                <MovieCard movie={movie} />
                            </Col>
                        ))}
                    </Row>
                )}
            </section>
        </div>
    );
};

export default MoviesPage;
