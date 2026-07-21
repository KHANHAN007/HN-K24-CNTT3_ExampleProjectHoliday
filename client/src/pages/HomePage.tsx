import { Button, Carousel, Col, message, Row, Spin, Typography } from 'antd'
import { useEffect, useState, useRef } from 'react'
import { moviesApi, newsApi, promotionsApi, bannersApi, favoritesApi } from '@routes/services';
import { Banner, HeroBanner, Movie, News, Promotion } from '@/types'
import { Link } from 'react-router-dom';
import { ROUTES } from '@config';
import '../styles/HomePage.css';
import MovieCard from '@/components/Movie/MovieCard';
import { useAuthStore } from '@/store/authStore';
const { Title } = Typography;
function HomePage() {
    const [nowShowingMovies, setNowShowingMovies] = useState<Movie[]>([]);
    const [comingSoonMovies, setComingSoonMovies] = useState<Movie[]>([]);
    const [promotions, setPromotions] = useState<Promotion[]>([]);
    const [news, setNews] = useState<News[]>([]);
    const [banners, setBanners] = useState<Banner[]>([]);
    const [loading, setLoading] = useState(true);
    const [currentSlide, setCurrentSlide] = useState(0);
    const [favoriteMovieIds, setFavoriteMovieIds] = useState<number[]>([]);
    const mainCarouselRef = useRef<any>(null);
    const { isAuthenticated } = useAuthStore();

    const heroBanners: HeroBanner[] = banners.map((banner): HeroBanner => {
        if (banner.type === 'event') {
            return {
                type: 'event',
                image: banner.image || '',
                title: banner.title,
                link: banner.link,
            }
        } else {
            const movie = nowShowingMovies.find(m => m.id === banner.movieId);
            if (movie) {
                return {
                    type: 'movie',
                    movie: movie,
                };
            }
            return {
                type: 'event',
                image: '',
            }
        }
    }).filter(b => b.type === 'movie' || b.image);
    useEffect(() => {
        fetchData();
    }, []);

    const fetchData = async () => {
        try {
            setLoading(true);
            const [nowShowing, comingSoon, promotionsData, newsData, bannersData] = await Promise.all([
                moviesApi.getNowShowing(),
                moviesApi.getComingSoon(),
                promotionsApi.getActive(),
                newsApi.getLatest(6),
                bannersApi.getActive(),
            ]);
            setNowShowingMovies(nowShowing.data || []);
            setComingSoonMovies(comingSoon.data || []);
            setPromotions(promotionsData.data || []);
            setNews(newsData.data || []);
            setBanners(bannersData.data || []);
            if (isAuthenticated()) {
                const favoritesData = await favoritesApi.getMovieIds();
                setFavoriteMovieIds(favoritesData.data || []);
            }
        } catch (error) {
            console.error('Error fetching data:', error);
            message.error('Không thể tải dữ liệu');
        } finally {
            setLoading(false);
        }
    };

    const handleToggleFavorite = async (movieId: number) => {
        if (!isAuthenticated()) {
            message.warning('Bạn cần đăng nhập để thêm phim yêu thích');
            return;
        }

        try {
            const response = await favoritesApi.toggleMovie(movieId);
            setFavoriteMovieIds(current => (
                response.data.favorite
                    ? Array.from(new Set([...current, movieId]))
                    : current.filter(id => id !== movieId)
            ));
            message.success(response.data.message);
        } catch (error) {
            console.error('Error toggling favorite:', error);
            message.error('Không thể cập nhật phim yêu thích');
        }
    };

    if (loading) {
        return (
            <div className='loading-container'>
                <Spin size="large" />
            </div>
        );
    }
    return (
        <div className="home-page">
            <section className="hero-section">
                <Carousel
                    ref={mainCarouselRef}
                    autoplay
                    autoplaySpeed={5000}
                    effect="fade"
                    className="hero-carousel"
                    beforeChange={(from, to) => setCurrentSlide(to)}
                >
                    {heroBanners.map((banner, index) => {
                        if (banner.type === 'event') {
                            return (
                                <div key={index} className="hero-slide">
                                    <div className="slide-elements">
                                        <div className="background-fade" style={{ backgroundImage: `url(${banner.image})` }} />
                                        <div className="cover-fade">
                                            <div className="cover-image">
                                                <img src={banner.image} alt="Banner" loading="lazy" />
                                            </div>
                                        </div>
                                        <div className="hero-vignette" />
                                    </div>
                                </div>
                            );
                        } else {
                            const movie = banner.movie;
                            return (
                                <div key={index} className="hero-slide">
                                    <div className="slide-elements">
                                        <div className="background-fade" style={{ backgroundImage: `url(${movie.banner || movie.poster})` }} />
                                        <div className="cover-fade">
                                            <div className="cover-image">
                                                <img src={movie.banner || movie.poster} alt={movie.title} loading="lazy" />
                                            </div>
                                        </div>
                                        <div className="hero-vignette" />
                                        <div className="safe-area">
                                            <div className="slide-content">
                                                <div className="media-item">
                                                    {movie.logo ? (
                                                        <div className="media-title-image">
                                                            <img src={movie.logo} alt={movie.title} loading="lazy" />
                                                        </div>
                                                    ) : (
                                                        <h3 className="media-title">
                                                            <Link to={ROUTES.MOVIE_DETAIL.replace(':id', String(movie.id))}>{movie.title}</Link>
                                                        </h3>
                                                    )}
                                                    {movie.englishTitle && (
                                                        <h3 className="media-alias-title">
                                                            <Link to={ROUTES.MOVIE_DETAIL.replace(':id', String(movie.id))}>{movie.englishTitle}</Link>
                                                        </h3>
                                                    )}
                                                    <div className="hl-tags">
                                                        <div className="tag-imdb"><span>{movie.rating || '8.5'}</span></div>
                                                        <div className="tag-classic"><span>{new Date(movie.releaseDate).getFullYear() || '2024'}</span></div>
                                                        <div className="tag-classic"><span>{movie.duration || '120'}p</span></div>
                                                    </div>
                                                    <div className="description lim-3">{movie.description}</div>
                                                    <div className="touch">
                                                        <Link className="button-play" to={ROUTES.MOVIE_DETAIL.replace(':id', String(movie.id))}>
                                                            <i className="fa-solid fa-play"></i>
                                                        </Link>
                                                        <div className="touch-group">
                                                            <button
                                                                type="button"
                                                                className={`item touch-divider favorite-button${favoriteMovieIds.includes(movie.id) ? ' favorite-active' : ''}`}
                                                                onClick={() => handleToggleFavorite(movie.id)}
                                                                title={favoriteMovieIds.includes(movie.id) ? 'Bỏ yêu thích' : 'Thêm vào yêu thích'}
                                                            >
                                                                {favoriteMovieIds.includes(movie.id) ? '♥' : '♡'}
                                                            </button>
                                                            <Link className="item" to={ROUTES.MOVIE_DETAIL.replace(':id', String(movie.id))} title="Xem thông tin phim">i</Link>
                                                        </div>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            );
                        }
                    })}
                </Carousel>

                {/* Thumbnail Navigation */}
                <div className="hero-thumbnails">
                    <div className="thumbnails-container">
                        {heroBanners.map((banner, index) => {
                            const image = banner.type === 'movie' ? (banner.movie.poster || banner.movie.banner) : banner.image;
                            return (
                                <div
                                    key={index}
                                    className={`thumbnail-item ${currentSlide === index ? 'active' : ''}`}
                                    onClick={() => mainCarouselRef.current?.goTo(index)}
                                >
                                    <img src={image} alt={banner.type === 'movie' ? banner.movie.title : 'Banner'} />
                                </div>
                            );
                        })}
                    </div>
                </div>
            </section>
            <section className="section movies-section">
                <Row gutter={[30, 16]}>
                    <Col xs={24} lg={18}>
                        <div className="main-content">
                            <div className="movies-list">
                                <div className="section-header">
                                    <Title level={2} className='section-text'>
                                        <span className="section-icon"></span> Phim đang chiếu
                                    </Title>
                                    <Link to={ROUTES.MOVIES}>
                                        <Button type="link" className="view-all-btn">
                                            Xem tất cả
                                        </Button>
                                    </Link>
                                </div>
                                <Row gutter={[32, 24]}>
                                    {nowShowingMovies.map((movie) => (
                                        <Col xs={12} sm={8} md={6} key={movie.id}>
                                            <MovieCard movie={movie} />
                                        </Col>
                                    ))}
                                </Row>
                            </div>
                            {comingSoonMovies.length > 0 && (
                                <div className="movies-list">
                                    <div className="section-header">
                                        <Title level={2} className='section-text'>
                                            <span className="section-icon"></span> Phim sắp chiếu
                                        </Title>
                                        <Link to={ROUTES.MOVIES}>
                                            <Button type="link" className="view-all-btn">
                                                Xem tất cả
                                            </Button>
                                        </Link>
                                    </div>
                                    <Row gutter={[32, 24]}>
                                        {comingSoonMovies.map((movie) => (
                                            <Col xs={12} sm={8} md={6} key={movie.id}>
                                                <MovieCard movie={movie} />
                                            </Col>
                                        ))}
                                    </Row>
                                </div>
                            )}
                        </div>
                    </Col>

                    <Col xs={24} lg={6}>
                        <div className="sidebar">
                            <div className="section-header">
                                <Title level={2} className='section-text'>Khuyến mãi</Title>
                                <Link to={ROUTES.PROMOTIONS}>
                                    <Button type="link" className="view-all-btn">
                                        Xem tất cả
                                    </Button>
                                </Link>
                            </div>
                            <div className="section-list">
                                {promotions.slice(0, 3).map((promo) => (
                                    <Link key={promo.id} className="section-card" to={`/promotions/${promo.id}`} title={promo.title}>
                                        {promo.image ? <img src={promo.image} alt={promo.title} /> : <span className="section-card-placeholder">{promo.title}</span>}
                                    </Link>
                                ))}
                            </div>

                            <div className="section-header" style={{ marginTop: 24 }}>
                                <Title level={2} className='section-text'>Sự kiện</Title>
                                <Link to={ROUTES.NEWS}>
                                    <Button type="link" className="view-all-btn">
                                        Xem tất cả
                                    </Button>
                                </Link>
                            </div>
                            <div className="section-list">
                                {news.slice(0, 3).map((item) => (
                                    <Link key={item.id} className="section-card" to={`/news/${item.slug}`} title={item.title}>
                                        {item.image ? <img src={item.image} alt={item.title} /> : <span className="section-card-placeholder">{item.title}</span>}
                                    </Link>
                                ))}
                            </div>
                        </div>
                    </Col>
                </Row>
            </section>
        </div>
    );
}

export default HomePage
