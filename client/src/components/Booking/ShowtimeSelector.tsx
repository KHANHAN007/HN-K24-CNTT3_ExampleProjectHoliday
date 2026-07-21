import { useState, useEffect } from 'react';
import { Button, Spin, message } from 'antd';
import dayjs from 'dayjs';
import { showtimesApi } from '@routes/services';
import { seatsApi } from '../../services/api/seatLock.api';
import { useBookingStore } from '@routes/stores';
import { useAuthStore } from '@routes/stores';
import { useNavigate } from 'react-router-dom';
import type { Showtime } from '../../types';
import { ROUTES } from '@/config';
import LoginRequiredModal from '../Auth/LoginRequiredModal';
dayjs.locale('vi');

interface ShowtimeSelectorProps {
    movieId: number;
    movie: any;
}

const ShowtimeSelector = ({ movieId, movie }: ShowtimeSelectorProps) => {
    const navigate = useNavigate();
    const { setShowtime, toggleSeat, selectedSeats, clearSeats, isSeatSelected, setMovie } = useBookingStore();
    const { isAuthenticated } = useAuthStore();

    const [allShowtimes, setAllShowtimes] = useState<Showtime[]>([]);
    const [selectedDate, setSelectedDate] = useState<string>('');
    const [selectedShowtime, setSelectedShowtime] = useState<Showtime | null>(null);
    const [bookedSeats, setBookedSeats] = useState<string[]>([]);
    const [loading, setLoading] = useState(false);
    const [timeLeft, setTimeLeft] = useState<number>(600); // 10 phút = 600 giây
    const [pricing, setPricing] = useState<{ standard: number; vip: number; couple: number } | null>(null);
    const [loadingPricing, setLoadingPricing] = useState(false);
    const [showLoginModal, setShowLoginModal] = useState(false);

    useEffect(() => {
        loadAllShowtimes();
    }, [movieId]);

    useEffect(() => {
        if (movie) {
            setMovie(movie);
        }
    }, [movie, setMovie]);

    useEffect(() => {
        setSelectedShowtime(null);
        clearSeats();
        setBookedSeats([]);
    }, [selectedDate, clearSeats]);
    useEffect(() => {
        if (!selectedShowtime) {
            setTimeLeft(600);
            return;
        }

        const timer = setInterval(() => {
            setTimeLeft((prev) => {
                if (prev <= 1) {
                    clearInterval(timer);
                    setSelectedShowtime(null);
                    clearSeats();
                    message.warning({
                        content: 'Hết thời gian chọn ghế! Vui lòng chọn lại.',
                        duration: 5,
                        style: { marginTop: '20vh' }
                    });
                    return 600;
                }
                return prev - 1;
            });
        }, 1000);

        return () => clearInterval(timer);
    }, [selectedShowtime]);

    const loadAllShowtimes = async () => {
        try {
            setLoading(true);
            const res = await showtimesApi.getByMovie(movieId, {});
            setAllShowtimes(res.data);
            if (res.data.length > 0) {
                const firstDate = res.data[0].showDate || res.data[0].date;
                setSelectedDate(firstDate);
            }
        } catch (error) {
            console.error('Error loading showtimes:', error);
        } finally {
            setLoading(false);
        }
    };
    const availableDates = Array.from(new Set(
        allShowtimes.map(st => st.showDate || st.date)
    )).sort().map(date => ({
        date,
        display: dayjs(date).isSame(dayjs(), 'day')
            ? 'Hôm nay'
            : dayjs(date).isSame(dayjs().add(1, 'day'), 'day')
                ? 'Ngày mai'
                : dayjs(date).format('DD/MM'),
        dayOfWeek: dayjs(date).format('dddd'),
    }));
    const showtimes = allShowtimes.filter(st =>
        (st.showDate || st.date) === selectedDate
    );

    const handleSelectShowtime = (showtime: Showtime) => {
        setSelectedShowtime(showtime);
        setShowtime(showtime);
        clearSeats();
        setBookedSeats([]);
    };

    const handleSeatClick = (seatId: string) => {
        if (!selectedShowtime) return;

        if (!pricing) {
            message.warning('Đang tải giá vé, vui lòng đợi...');
            return;
        }

        const config = getScreenConfig(selectedShowtime.screenId);
        const { vipRows, coupleRows } = config;
        const row = seatId[0];
        let seatType: 'standard' | 'vip' | 'couple' = 'standard';
        let seatPrice = pricing.standard;

        if (coupleRows.includes(row)) {
            seatType = 'couple';
            seatPrice = pricing.couple;
        } else if (vipRows.includes(row)) {
            seatType = 'vip';
            seatPrice = pricing.vip;
        }

        toggleSeat({
            id: seatId,
            row: row,
            number: parseInt(seatId.substring(1)),
            type: seatType,
            price: seatPrice,
            status: 'available'
        });
    };

    const handleConfirmBooking = () => {
        if (!isAuthenticated()) {
            setShowLoginModal(true);
            return;
        }

        if (selectedShowtime && selectedSeats.length > 0) {
            navigate('/payment');
        }
    };


    useEffect(() => {
        if (selectedShowtime) {
            loadBookedSeats(selectedShowtime.id);
            loadPricing(selectedShowtime.id);
        }
    }, [selectedShowtime]);

    const loadBookedSeats = async (showtimeId: number) => {
        try {
            const res = await seatsApi.getBookedSeats(showtimeId);
            setBookedSeats(res.data || []);
        } catch (error) {
            console.error('Error loading booked seats:', error);
        }
    };

    const loadPricing = async (showtimeId: number) => {
        try {
            setLoadingPricing(true);
            const res = await showtimesApi.getPricing(showtimeId);
            setPricing(res.data.prices);
        } catch (error) {
            console.error('Error loading pricing:', error);
            message.error('Không thể tải giá vé. Vui lòng thử lại.');
            setPricing(null);
        } finally {
            setLoadingPricing(false);
        }
    };

    const getScreenConfig = (screenId: number) => {
        const configs: Record<number, {
            rows: string[];
            layout: { [key: string]: (number | null)[] };
            vipRows: string[];
            coupleRows: string[];
        }> = {
            1: {
                // Phòng 1: Realistic layout with aisles
                rows: ['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I'],
                layout: {
                    'A': [1, 2, 3, 4, 5, null, 6, 7, 8, 9, 10],
                    'B': [1, 2, 3, 4, 5, null, 6, 7, 8, 9, 10],
                    'C': [1, 2, 3, 4, 5, null, 6, 7, 8, 9, 10],
                    'D': [1, 2, 3, 4, 5, 6, null, 7, 8, 9, 10, 11, 12],
                    'E': [1, 2, 3, 4, 5, 6, null, 7, 8, 9, 10, 11, 12],
                    'F': [1, 2, 3, 4, 5, 6, null, 7, 8, 9, 10, 11, 12],
                    'G': [1, 2, 3, 4, 5, 6, null, 7, 8, 9, 10, 11, 12],
                    'H': [null, 1, 2, 3, 4, null, 5, 6, 7, 8, null],
                    'I': [null, 1, 2, 3, 4, null, 5, 6, 7, 8, null],
                },
                vipRows: ['D', 'E', 'F', 'G'],
                coupleRows: ['H', 'I'],
            },
            2: {
                // Phòng 2: Standard + VIP
                rows: ['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H'],
                layout: {
                    'A': [1, 2, 3, 4, 5, null, 6, 7, 8, 9, 10],
                    'B': [1, 2, 3, 4, 5, null, 6, 7, 8, 9, 10],
                    'C': [1, 2, 3, 4, 5, 6, null, 7, 8, 9, 10, 11],
                    'D': [1, 2, 3, 4, 5, 6, null, 7, 8, 9, 10, 11],
                    'E': [1, 2, 3, 4, 5, 6, null, 7, 8, 9, 10, 11],
                    'F': [1, 2, 3, 4, 5, 6, null, 7, 8, 9, 10, 11],
                    'G': [1, 2, 3, 4, 5, 6, null, 7, 8, 9, 10, 11],
                    'H': [1, 2, 3, 4, 5, 6, null, 7, 8, 9, 10, 11],
                },
                vipRows: ['D', 'E', 'F', 'G'],
                coupleRows: [],
            },
            3: {
                // Phòng 3: All Standard
                rows: ['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I'],
                layout: {
                    'A': [1, 2, 3, 4, null, 5, 6, 7, 8],
                    'B': [1, 2, 3, 4, null, 5, 6, 7, 8],
                    'C': [1, 2, 3, 4, null, 5, 6, 7, 8],
                    'D': [1, 2, 3, 4, null, 5, 6, 7, 8],
                    'E': [1, 2, 3, 4, null, 5, 6, 7, 8],
                    'F': [1, 2, 3, 4, null, 5, 6, 7, 8],
                    'G': [1, 2, 3, 4, null, 5, 6, 7, 8],
                    'H': [1, 2, 3, 4, null, 5, 6, 7, 8],
                    'I': [1, 2, 3, 4, null, 5, 6, 7, 8],
                },
                vipRows: [],
                coupleRows: [],
            },
            4: {
                // Phòng 4: Standard + Couple
                rows: ['A', 'B', 'C', 'D', 'E', 'F', 'G'],
                layout: {
                    'A': [1, 2, 3, 4, 5, null, 6, 7, 8, 9, 10],
                    'B': [1, 2, 3, 4, 5, null, 6, 7, 8, 9, 10],
                    'C': [1, 2, 3, 4, 5, null, 6, 7, 8, 9, 10],
                    'D': [1, 2, 3, 4, 5, null, 6, 7, 8, 9, 10],
                    'E': [1, 2, 3, 4, 5, null, 6, 7, 8, 9, 10],
                    'F': [null, 1, 2, 3, 4, null, 5, 6, 7, 8, null],
                    'G': [null, 1, 2, 3, 4, null, 5, 6, 7, 8, null],
                },
                vipRows: [],
                coupleRows: ['F', 'G'],
            },
            5: {
                // Phòng 5: VIP Heavy
                rows: ['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H'],
                layout: {
                    'A': [1, 2, 3, 4, null, 5, 6, 7, 8],
                    'B': [1, 2, 3, 4, 5, null, 6, 7, 8, 9, 10],
                    'C': [1, 2, 3, 4, 5, 6, null, 7, 8, 9, 10, 11, 12],
                    'D': [1, 2, 3, 4, 5, 6, null, 7, 8, 9, 10, 11, 12],
                    'E': [1, 2, 3, 4, 5, 6, null, 7, 8, 9, 10, 11, 12],
                    'F': [1, 2, 3, 4, 5, 6, null, 7, 8, 9, 10, 11, 12],
                    'G': [1, 2, 3, 4, 5, 6, null, 7, 8, 9, 10, 11, 12],
                    'H': [null, 1, 2, 3, 4, null, 5, 6, 7, 8, null],
                },
                vipRows: ['C', 'D', 'E', 'F', 'G'],
                coupleRows: ['H'],
            },
        };

        return configs[screenId] || configs[1];
    };

    const generateSeatLayout = () => {
        if (!selectedShowtime) return [];

        const config = getScreenConfig(selectedShowtime.screenId);
        const { rows, layout, vipRows, coupleRows } = config;

        return rows.map(row => {
            const rowLayout = layout[row];

            return {
                row,
                seats: rowLayout.map((seatNum) => {
                    if (seatNum === null) {
                        return null;
                    }

                    const seatId = `${row}${seatNum}`;
                    return {
                        id: seatId,
                        type: coupleRows.includes(row) ? 'couple' : vipRows.includes(row) ? 'vip' : 'standard',
                        status: bookedSeats.includes(seatId) ? 'booked' : 'available',
                    };
                })
            };
        });
    };

    const seatLayout = selectedShowtime ? generateSeatLayout() : [];

    // Total price is calculated by store
    const totalPrice = selectedSeats.reduce((sum, seat) => sum + (seat.price || 0), 0);
    const showtimesByTheater = showtimes.reduce<Record<string, Showtime[]>>((groups, showtime) => {
        const theaterName = showtime.theaterName || `Rạp #${showtime.theaterId || 'NCC'}`;
        if (!groups[theaterName]) {
            groups[theaterName] = [];
        }
        groups[theaterName].push(showtime);
        return groups;
    }, {});

    return (
        <div className='showtime'>
            <div className="showtimes-section-title">
                <span>Lịch chiếu</span>
                <h2>Chọn ngày và suất chiếu</h2>
            </div>

            <div className="date-selector-container">
                {availableDates.map((d) => {
                    const dayNum = dayjs(d.date).date();
                    const month = dayjs(d.date).format('[Th.] M');
                    const weekday = dayjs(d.date).format('dddd').replace(/^./, c => c.toUpperCase());

                    return (
                        <div
                            key={d.date}
                            className={`date-card ${selectedDate === d.date ? 'selected' : ''}`}
                            onClick={() => setSelectedDate(d.date)}
                        >
                            <div className="date-month">{month}</div>
                            <div className="date-day">{dayNum}</div>
                            <div className="date-weekday">{weekday}</div>
                        </div>
                    );
                })}
            </div>

            {loading ? (
                <div style={{ textAlign: 'center', padding: '40px' }}>
                    <Spin size="large" />
                </div>
            ) : showtimes.length === 0 ? (
                <div className="legacy-empty-state">Không có suất chiếu trong ngày này</div>
            ) : (
                <div className="time-slots-grid">
                    <span className="showtime-warning-text">
                        <strong>Lưu ý: </strong>
                        Khán giả dưới 13 tuổi chỉ chọn suất chiếu kết thúc trước 22h và khán giả dưới 16 tuổi chỉ chọn suất chiếu kết thúc trước 23h.
                    </span>

                    {Object.entries(showtimesByTheater).map(([theaterName, theaterShowtimes]) => (
                        <div className="cinema-showtime-card" key={theaterName}>
                            <div className="cinema-info">
                                <h4>{theaterName}</h4>
                                <p>{theaterShowtimes[0]?.theaterName || 'NCC Cinema'}</p>
                            </div>
                            <div className='button-group'>
                                {theaterShowtimes.map((showtime) => (
                                    <button
                                        key={showtime.id}
                                        className={`time-slot ${selectedShowtime?.id === showtime.id ? 'selected' : ''} ${showtime.availableSeats === 0 ? 'disabled' : ''}`}
                                        onClick={() => handleSelectShowtime(showtime)}
                                        disabled={showtime.availableSeats === 0}
                                    >
                                        <div className="time-slot-time">{(showtime.showTime || showtime.time || '').slice(0, 5)}</div>
                                        <div className="time-slot-screen">{showtime.screenName || `Phòng ${showtime.screenId}`}</div>
                                        <div className="time-slot-format">{showtime.format} - {showtime.language}</div>
                                        <div className="showtime-available">
                                            {showtime.availableSeats > 0 ? `${showtime.availableSeats} ghế trống` : 'Hết ghế'}
                                        </div>
                                    </button>
                                ))}
                            </div>
                        </div>
                    ))}

                    {
                        selectedShowtime && (
                            <div className="seat-selection-section">
                                <div className='time-direction'>
                                    <span
                                        style={{
                                            color: '#FFF',
                                            textAlign: 'center',
                                            fontFamily: 'montserrat, sans-serif',
                                            fontSize: '14px',
                                            fontStyle: 'normal',
                                            fontWeight: 700,
                                            lineHeight: '20px',
                                        }}
                                    >
                                        Giờ chiếu: {(selectedShowtime.showTime || selectedShowtime.time || '').slice(0, 5)}
                                    </span>
                                    <div className='time-box'>
                                        Thời gian chọn ghế:
                                        <span style={{
                                            color: timeLeft <= 60 ? '#EF4444' : '#DDA909',
                                            fontWeight: 700,
                                            fontSize: '18px',
                                            marginLeft: '8px'
                                        }}>
                                            {Math.floor(timeLeft / 60)}:{String(timeLeft % 60).padStart(2, '0')}
                                        </span>
                                    </div>
                                </div>
                                <div className="screen-indicator">
                                    <img src="https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/phongphim.png" alt="" style={{ objectFit: 'cover', width: '100%' }} />
                                    <div className="screen-text">{selectedShowtime.screenName || `Phòng chiếu số ${selectedShowtime.screenId}`}</div>
                                </div>

                                {loadingPricing ? (
                                    <div style={{ textAlign: 'center', padding: '40px', color: '#999' }}>
                                        <Spin size="large" />
                                        <div style={{ marginTop: '16px', fontSize: '14px' }}>Đang tải giá vé...</div>
                                    </div>
                                ) : !pricing ? (
                                    <div style={{ textAlign: 'center', padding: '40px', color: '#EF4444' }}>
                                        <div style={{ fontSize: '16px', fontWeight: 600 }}>Không thể tải giá vé</div>
                                        <div style={{ marginTop: '8px', fontSize: '14px' }}>Vui lòng chọn lại suất chiếu</div>
                                    </div>
                                ) : (
                                    <>
                                        <div className="seat-grid">
                                            {seatLayout.map((rowData) => (
                                                <div key={rowData.row} className="seat-row">
                                                    <div className="seats">
                                                        {rowData.seats.map((seat, index) => {
                                                            if (seat === null) {
                                                                return <div key={`${rowData.row}-aisle-${index}`} className="seat-aisle"></div>;
                                                            }

                                                            return (
                                                                <button
                                                                    key={seat.id}
                                                                    className={`seat ${seat.type} ${seat.status} ${isSeatSelected(seat.id) ? 'selected' : ''}`}
                                                                    onClick={() => seat.status === 'available' && handleSeatClick(seat.id)}
                                                                    disabled={seat.status === 'booked'}
                                                                >
                                                                    {seat.id}
                                                                </button>
                                                            );
                                                        })}
                                                    </div>
                                                </div>
                                            ))}
                                        </div>

                                        <div className="seat-legend">
                                            <div className="legend-item">
                                                <span className="legend-box booked"></span>
                                                <span>Đã đặt</span>
                                            </div>
                                            <div className="legend-item">
                                                <span className="legend-box selected"></span>
                                                <span>Ghế đang chọn</span>
                                            </div>
                                            <div className="legend-item">
                                                <span className="legend-box standard"></span>
                                                <span>Ghế thường</span>
                                            </div>
                                            <div className="legend-item">
                                                <span className="legend-box vip"></span>
                                                <span>Ghế vip</span>
                                            </div>
                                            <div className="legend-item">
                                                <span className="legend-box couple"></span>
                                                <span>Ghế đôi</span>
                                            </div>
                                        </div>

                                        <div className="booking-summary">
                                            <div className="summary-info">
                                                <span style={{
                                                    color: '#ffffffd5', fontFamily: 'montserrat, sans-serif', fontSize: 16, lineHeight: '24px',
                                                }}>Ghế đã chọn: </span>
                                                <span className="selected-seats-text">
                                                    {selectedSeats.length > 0 ? selectedSeats.map(s => s.id).join(', ') : 'Chưa chọn ghế'}
                                                </span>
                                                <p>Tổng tiền: <strong style={{ color: '#ED2C34' }}>{totalPrice.toLocaleString('vi-VN')}đ</strong></p>
                                            </div>
                                            <div className='buttons-pay'>
                                                <Button
                                                    size="large"
                                                    onClick={() => {
                                                        setSelectedShowtime(null);
                                                        clearSeats();
                                                        setBookedSeats([]);
                                                        setPricing(null);
                                                    }}
                                                    className='btn-back'
                                                >
                                                    Quay lại
                                                </Button>
                                                <Button
                                                    type="primary"
                                                    size="large"
                                                    onClick={handleConfirmBooking}
                                                    disabled={selectedSeats.length === 0}
                                                    className='btn-pay'
                                                >
                                                    Thanh toán
                                                </Button>
                                            </div>
                                        </div>
                                    </>
                                )}
                            </div>
                        )
                    }
                </div >
            )}

            <LoginRequiredModal
                open={showLoginModal}
                onClose={() => setShowLoginModal(false)}
            />
        </div >
    );
};

export default ShowtimeSelector;
