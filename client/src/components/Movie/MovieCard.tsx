import { Card, Tag, Button, message } from 'antd';
import { PlayCircleOutlined, HeartOutlined, HeartFilled, InfoCircleOutlined } from '@ant-design/icons';
import { Link, useNavigate } from 'react-router-dom';
import { useEffect, useState } from 'react';
import { ROUTES } from '@config';
import { useGenres } from '@/hooks/useGenres';
import { favoritesApi } from '@/services/api';
import { useAuthStore } from '@/store/authStore';
import type { Movie } from '@/types';
import '../../styles/MovieCard.css';

const { Meta } = Card;

interface MovieCardProps {
    movie: Movie;
}

const MovieCard = ({ movie }: MovieCardProps) => {
    const movieDetailPath = ROUTES.MOVIE_DETAIL.replace(':id', String(movie.id));
    const { getGenreNames } = useGenres();
    const genreText = getGenreNames(movie.genreIds);
    const navigate = useNavigate();
    const { isAuthenticated } = useAuthStore();
    const [isFavorite, setIsFavorite] = useState(false);
    const [savingFavorite, setSavingFavorite] = useState(false);

    useEffect(() => {
        if (!isAuthenticated()) {
            setIsFavorite(false);
            return;
        }

        favoritesApi.getMovieIds()
            .then(response => setIsFavorite((response.data || []).includes(movie.id)))
            .catch(() => setIsFavorite(false));
    }, [movie.id, isAuthenticated]);

    const handleFavoriteClick = async (e: React.MouseEvent) => {
        e.preventDefault();
        e.stopPropagation();

        if (!isAuthenticated()) {
            message.warning('Bạn cần đăng nhập để thêm phim yêu thích');
            navigate('/login');
            return;
        }

        try {
            setSavingFavorite(true);
            const response = await favoritesApi.toggleMovie(movie.id);
            setIsFavorite(response.data.favorite);
            message.success(response.data.message);
        } catch (error) {
            console.error('Error toggling favorite:', error);
            message.error('Không thể cập nhật phim yêu thích');
        } finally {
            setSavingFavorite(false);
        }
    };

    const handleInfoClick = (e: React.MouseEvent) => {
        e.preventDefault();
        e.stopPropagation();
        navigate(movieDetailPath);
    };

    const handlePlayClick = (e: React.MouseEvent) => {
        e.preventDefault();
        e.stopPropagation();
        navigate(movieDetailPath);
    };

    return (
        <Card
            hoverable
            className="movie-card"
            style={{ background: 'transparent', border: 'none', height: 'auto' }}
            cover={
                <div className="movie-card-cover">
                    <img alt={movie.title} src={movie.poster} />
                    <div className="movie-card-overlay">
                        <div className="movie-card-actions">
                            <Button
                                type="text"
                                shape="circle"
                                size="large"
                                icon={isFavorite ? <HeartFilled /> : <HeartOutlined />}
                                loading={savingFavorite}
                                className={`action-button favorite-button${isFavorite ? ' favorite-active' : ''}`}
                                onClick={handleFavoriteClick}
                            />
                            <Button className="button-play" onClick={handlePlayClick}>
                                <i className="fa-solid fa-play"></i>
                            </Button>
                            <Button
                                type="text"
                                shape="circle"
                                size="large"
                                icon={<InfoCircleOutlined />}
                                className="action-button info-button"
                                onClick={handleInfoClick}
                            />
                        </div>
                    </div>
                </div>
            }
        >
            <Link to={movieDetailPath} className='movie-card-body-link'>
                <Meta
                    description={
                        <div className="movie-info">
                            <span className='movie-info-text'>{genreText}</span>
                            <span className='movie-info-text'>{movie.releaseDate}</span>
                        </div>
                    }
                />
                <div className="movie-title">{movie.title}</div>
            </Link>
        </Card>
    );
};

export default MovieCard;
