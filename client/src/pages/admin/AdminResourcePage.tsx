import { useEffect, useMemo, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, DatePicker, Form, Input, InputNumber, Modal, Select, Spin, TimePicker, message } from 'antd';
import dayjs from 'dayjs';
import axiosInstance from '@/services/axios';
import { moviesApi } from '@/services/api/movies.api';
import { bookingsApi } from '@/services/api/bookings.api';
import { theatersApi } from '@/services/api/theaters.api';
import { screensApi } from '@/services/api/screens.api';
import { showtimesApi } from '@/services/api/showtimes.api';
import { genresApi, newsApi, promotionsApi, ticketPricesApi } from '@/services/api/common.api';
import { bannersApi } from '@/services/api';
import type { Banner, Booking, Genre, Movie, News, Promotion, Screen, Showtime, Theater, TicketPrice, User } from '@/types';

type Kind = 'banners' | 'news' | 'promotions' | 'ticket-prices' | 'movies' | 'genres' | 'theaters' | 'rooms' | 'showtimes' | 'bookings' | 'users' | 'reports';
type Row = Record<string, any>;

const pageMeta: Record<Kind, { eyebrow: string; title: string; subtitle: string; className: string }> = {
    banners: { eyebrow: 'Marketing', title: 'Quản lý banner trang chủ', subtitle: 'Điều khiển banner phim, sự kiện, thứ tự hiển thị và trạng thái xuất bản.', className: 'admin-banners-page' },
    news: { eyebrow: 'Content', title: 'Quản lý tin tức', subtitle: 'Xuất bản tin điện ảnh, sự kiện và nội dung truyền thông cho trang người dùng.', className: 'admin-news-page' },
    promotions: { eyebrow: 'Marketing', title: 'Quản lý khuyến mãi', subtitle: 'Theo dõi chương trình ưu đãi, thời hạn áp dụng và trạng thái hiển thị.', className: 'admin-promotions-page' },
    'ticket-prices': { eyebrow: 'Pricing', title: 'Quản lý giá vé', subtitle: 'Theo dõi bảng giá theo loại ghế, ngày chiếu và định dạng phòng chiếu.', className: 'admin-ticket-prices-page' },
    movies: { eyebrow: 'Content', title: 'Quản lý phim', subtitle: 'Quản lý nội dung phim, poster, trailer, trạng thái và thông tin phát hành.', className: 'admin-movies-page' },
    genres: { eyebrow: 'Catalog', title: 'Quản lý thể loại', subtitle: 'Tổ chức danh mục thể loại để người dùng lọc phim nhanh hơn.', className: 'admin-genres-page' },
    theaters: { eyebrow: 'Venues', title: 'Quản lý rạp', subtitle: 'Quản lý hệ thống rạp, địa chỉ, thành phố, tiện ích và trạng thái hoạt động.', className: 'admin-theaters-page' },
    rooms: { eyebrow: 'Rooms', title: 'Quản lý phòng chiếu', subtitle: 'Quản lý phòng, loại màn hình, sức chứa và trạng thái theo từng rạp.', className: 'admin-rooms-page' },
    showtimes: { eyebrow: 'Schedule', title: 'Quản lý suất chiếu', subtitle: 'Lập lịch phim theo rạp, phòng, ngày giờ, giá vé và số ghế.', className: 'admin-showtimes-page' },
    bookings: { eyebrow: 'Bookings', title: 'Quản lý đặt vé', subtitle: 'Theo dõi giao dịch vé, trạng thái thanh toán và thông tin suất chiếu.', className: 'admin-bookings-page' },
    users: { eyebrow: 'Accounts', title: 'Quản lý người dùng', subtitle: 'Kiểm soát vai trò, trạng thái tài khoản và thông tin thành viên.', className: 'admin-users-page' },
    reports: { eyebrow: 'Analytics', title: 'Báo cáo doanh thu', subtitle: 'Tổng hợp doanh thu, đơn hàng và hiệu suất theo phim/rạp.', className: 'admin-reports-page' },
};

const currency = (value?: number) => Number(value || 0).toLocaleString('vi-VN') + ' ₫';
const date = (value?: string) => value ? new Intl.DateTimeFormat('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' }).format(new Date(value)) : '-';
const time = (value?: string) => value ? value.slice(0, 5) : '-';

const statusTag = (value?: string) => {
    const normalized = String(value || '-');
    const cls = ['active', 'published', 'completed', 'confirmed', 'paid', 'success', 'now-showing'].includes(normalized.toLowerCase())
        ? 'tag-green'
        : ['pending', 'draft', 'coming-soon'].includes(normalized.toLowerCase()) ? 'tag-gold' : 'tag-red';
    return <span className={`ant-tag ${cls}`}>{normalized}</span>;
};

const getSearchableText = (row: Row) => Object.values(row).join(' ').toLowerCase();
const columnCount = (kind: Kind) => tableHeads[kind].length || 1;
const canCreate = (kind: Kind) => ['banners', 'news', 'promotions', 'movies', 'genres', 'theaters', 'rooms', 'showtimes'].includes(kind);

const tableHeads: Record<Kind, string[]> = {
    banners: ['Thứ tự', 'Preview', 'Loại', 'Nội dung', 'Ngày tạo', 'Trạng thái', 'Thao tác'],
    news: ['Ảnh', 'Tiêu đề', 'Danh mục', 'Tác giả', 'Ngày đăng', 'Lượt xem', 'Trạng thái'],
    promotions: ['Ảnh', 'Tiêu đề', 'Giảm giá', 'Hiệu lực', 'Trạng thái'],
    'ticket-prices': ['Loại ghế', 'Ngày', 'Phòng', 'Giá'],
    movies: ['Poster', 'Tên phim', 'Thể loại', 'Thời lượng', 'Khởi chiếu', 'Trạng thái', 'Thao tác'],
    genres: ['Tên', 'Slug', 'Mô tả'],
    theaters: ['Tên rạp', 'Địa chỉ', 'Thành phố', 'Điện thoại', 'Trạng thái', 'Thao tác'],
    rooms: ['Tên phòng', 'Rạp', 'Loại', 'Số hàng', 'Ghế/hàng', 'Tổng ghế', 'Trạng thái', 'Thao tác'],
    showtimes: ['Phim', 'Rạp', 'Phòng', 'Ngày giờ', 'Định dạng', 'Giá', 'Ghế trống', 'Trạng thái', 'Thao tác'],
    bookings: ['Mã', 'Khách', 'Phim', 'Ngày chiếu', 'Ghế', 'Tổng tiền', 'Thanh toán', 'Booking', 'Ngày đặt', 'Thao tác'],
    users: ['Họ tên', 'Email', 'Điện thoại', 'Vai trò', 'Hạng', 'Trạng thái'],
    reports: [],
};

const AdminResourcePage = () => {
    const { resource = 'movies' } = useParams<{ resource: Kind }>();
    const kind = (resource as Kind) || 'movies';
    const meta = pageMeta[kind] || pageMeta.movies;
    const [rows, setRows] = useState<Row[]>([]);
    const [loading, setLoading] = useState(true);
    const [query, setQuery] = useState('');
    const [status, setStatus] = useState('');
    const [createOpen, setCreateOpen] = useState(false);
    const [saving, setSaving] = useState(false);
    const [movies, setMovies] = useState<Movie[]>([]);
    const [theaters, setTheaters] = useState<Theater[]>([]);
    const [screens, setScreens] = useState<Screen[]>([]);
    const [selectedTheaterId, setSelectedTheaterId] = useState<number | null>(null);
    const [form] = Form.useForm();

    useEffect(() => {
        const fetchRows = async () => {
            try {
                setLoading(true);
                if (kind === 'movies') setRows((await moviesApi.getAll()).data as Movie[]);
                if (kind === 'genres') setRows((await genresApi.getAll()).data as Genre[]);
                if (kind === 'theaters') setRows((await theatersApi.getAll()).data as Theater[]);
                if (kind === 'rooms') setRows((await screensApi.getAll()).data as Screen[]);
                if (kind === 'showtimes') setRows((await showtimesApi.getAll()).data as Showtime[]);
                if (kind === 'bookings') setRows((await bookingsApi.getAll()).data as Booking[]);
                if (kind === 'users') setRows((await axiosInstance.get<User[]>('/users')).data);
                if (kind === 'banners') setRows((await bannersApi.getAll()).data as Banner[]);
                if (kind === 'news') setRows((await newsApi.getAll()).data as News[]);
                if (kind === 'promotions') setRows((await promotionsApi.getAll()).data as Promotion[]);
                if (kind === 'ticket-prices') setRows((await ticketPricesApi.getAll()).data as TicketPrice[]);
                if (kind === 'reports') setRows([]);
            } catch (error) {
                console.error(`Error loading admin ${kind}:`, error);
                message.error('Không thể tải dữ liệu admin');
            } finally {
                setLoading(false);
            }
        };

        fetchRows();
    }, [kind]);

    useEffect(() => {
        if (!createOpen || !canCreate(kind)) return;

        const fetchOptions = async () => {
            try {
                const [movieRes, theaterRes, screenRes] = await Promise.all([
                    ['banners', 'showtimes'].includes(kind) ? moviesApi.getAll() : Promise.resolve({ data: [] as Movie[] }),
                    ['rooms', 'showtimes'].includes(kind) ? theatersApi.getAll() : Promise.resolve({ data: [] as Theater[] }),
                    kind === 'showtimes' ? screensApi.getAll() : Promise.resolve({ data: [] as Screen[] }),
                ]);
                setMovies(movieRes.data || []);
                setTheaters(theaterRes.data || []);
                setScreens(screenRes.data || []);
            } catch (error) {
                console.error('Error loading showtime form options:', error);
                message.error('Không thể tải dữ liệu form suất chiếu');
            }
        };

        fetchOptions();
    }, [kind, createOpen]);

    const filteredRows = useMemo(() => rows.filter(row => {
        const matchesQuery = !query || getSearchableText(row).includes(query.toLowerCase());
        const rowStatus = String(row.status || row.bookingStatus || row.paymentStatus || '');
        const matchesStatus = !status || rowStatus.toLowerCase() === status.toLowerCase();
        return matchesQuery && matchesStatus;
    }), [rows, query, status]);

    const handleDelete = async (id: number) => {
        if (!window.confirm('Bạn có chắc muốn xóa mục này?')) return;
        try {
            if (kind === 'movies') await moviesApi.delete(id);
            if (kind === 'theaters') await theatersApi.delete(id);
            if (kind === 'rooms') await screensApi.delete(id);
            if (kind === 'showtimes') await showtimesApi.delete(id);
            setRows(current => current.filter(row => row.id !== id));
            message.success('Đã xóa');
        } catch (error) {
            console.error('Delete error:', error);
            message.error('Chức năng xóa mục này chưa có REST endpoint hoặc đang bị ràng buộc dữ liệu');
        }
    };

    const refreshRows = async () => {
        if (kind === 'banners') setRows((await bannersApi.getAll()).data as Banner[]);
        if (kind === 'news') setRows((await newsApi.getAll()).data as News[]);
        if (kind === 'promotions') setRows((await promotionsApi.getAll()).data as Promotion[]);
        if (kind === 'movies') setRows((await moviesApi.getAll()).data as Movie[]);
        if (kind === 'genres') setRows((await genresApi.getAll()).data as Genre[]);
        if (kind === 'theaters') setRows((await theatersApi.getAll()).data as Theater[]);
        if (kind === 'rooms') setRows((await screensApi.getAll()).data as Screen[]);
        if (kind === 'showtimes') {
            setRows((await showtimesApi.getAll()).data as Showtime[]);
        }
    };

    const openCreateModal = () => {
        if (!canCreate(kind)) {
            return;
        }
        form.resetFields();
        setSelectedTheaterId(null);
        setCreateOpen(true);
        setTimeout(() => {
            form.setFieldsValue(defaultFormValues(kind));
        }, 0);
    };

    const handleCreate = async () => {
        try {
            const values = await form.validateFields();
            setSaving(true);
            const payload = buildCreatePayload(kind, values);
            const response = await createResource(kind, payload);
            if (response) {
                setRows(current => [response, ...current]);
            }
            await refreshRows();
            setCreateOpen(false);
            message.success('Đã thêm mới');
        } catch (error) {
            if ((error as any)?.errorFields) return;
            console.error(`Create ${kind} error:`, error);
            message.error('Không thể thêm mới. Kiểm tra lại dữ liệu nhập.');
        } finally {
            setSaving(false);
        }
    };

    const renderHeader = () => (
        <div className="page-header">
            <div>
                <span className="admin-eyebrow">{meta.eyebrow}</span>
                <h2>{meta.title}</h2>
                <p className="admin-page-subtitle">{meta.subtitle}</p>
            </div>
            {canCreate(kind) && (
                <div className="admin-page-actions">
                    <Button type="primary" onClick={openCreateModal}>+ Thêm mới</Button>
                </div>
            )}
        </div>
    );

    const renderFilters = () => (
        <div className="admin-card admin-filter-card">
            <div className="admin-filter-form">
                <div className="admin-filter-field-wide">
                    <label className="form-label">Tìm kiếm</label>
                    <Input className="form-control" value={query} onChange={event => setQuery(event.target.value)} placeholder="Tìm theo tên, mã, trạng thái, nội dung..." />
                </div>
                <div className="admin-filter-field">
                    <label className="form-label">Trạng thái</label>
                    <Select
                        className="admin-filter-select"
                        value={status || undefined}
                        allowClear
                        onChange={value => setStatus(value || '')}
                        placeholder="Tất cả"
                        options={[
                            { value: 'active', label: 'Active' },
                            { value: 'inactive', label: 'Inactive' },
                            { value: 'published', label: 'Published' },
                            { value: 'draft', label: 'Draft' },
                            { value: 'pending', label: 'Pending' },
                            { value: 'confirmed', label: 'Confirmed' },
                            { value: 'cancelled', label: 'Cancelled' },
                        ]}
                    />
                </div>
                <div className="admin-filter-actions">
                    <Button type="primary">Lọc</Button>
                    <Button onClick={() => { setQuery(''); setStatus(''); }}>Xóa lọc</Button>
                </div>
            </div>
        </div>
    );

    const renderRows = () => {
        if (kind === 'reports') {
            return <ReportsView />;
        }

        return (
            <div className="admin-card admin-table-card">
                <div className="admin-table-toolbar">
                    <div>
                        <span className="admin-eyebrow">Data table</span>
                        <div className="admin-card-title">{meta.title}</div>
                    </div>
                    <div className="admin-table-count">{filteredRows.length} bản ghi</div>
                </div>
                <div className="admin-card-body overflow-auto admin-table-shell">
                    <table className="table table-hover admin-table admin-data-table">
                        <thead>{renderTableHead(kind)}</thead>
                        <tbody>
                            {loading && <tr><td colSpan={columnCount(kind)} className="admin-empty-state"><Spin /></td></tr>}
                            {!loading && filteredRows.length === 0 && <tr><td colSpan={columnCount(kind)} className="admin-empty-state">Chưa có dữ liệu</td></tr>}
                            {!loading && filteredRows.map(row => renderTableRow(kind, row, handleDelete))}
                        </tbody>
                    </table>
                </div>
            </div>
        );
    };

    return (
        <div className={`admin-page ${meta.className}`}>
            {renderHeader()}
            {kind !== 'reports' && renderFilters()}
            {renderRows()}
            {canCreate(kind) && (
                <Modal
                    title={`Thêm mới ${meta.title.replace('Quản lý ', '').toLowerCase()}`}
                    open={createOpen}
                    onCancel={() => setCreateOpen(false)}
                    onOk={handleCreate}
                    afterOpenChange={(open) => {
                        if (open) {
                            form.setFieldsValue(defaultFormValues(kind));
                        }
                    }}
                    confirmLoading={saving}
                    okText="Lưu"
                    cancelText="Hủy"
                    width={820}
                    className="admin-form-modal"
                    maskClosable={false}
                    destroyOnHidden
                >
                    <Form form={form} layout="vertical" className="admin-modal-form">
                        <div className="admin-modal-grid">{renderCreateFields(kind, { movies, theaters, screens, selectedTheaterId, setSelectedTheaterId, form })}</div>
                    </Form>
                </Modal>
            )}
        </div>
    );
};

const renderTableHead = (kind: Kind) => {
    return <tr>{tableHeads[kind].map(head => <th key={head}>{head}</th>)}</tr>;
};

const renderTableRow = (kind: Kind, row: Row, onDelete: (id: number) => void) => {
    if (kind === 'banners') return <tr key={row.id}><td className="admin-cell-number">{row.displayOrder || row.order}</td><td>{row.image ? <img src={row.image} className="admin-thumb admin-banner-thumb" alt="" /> : <span className="admin-muted-cell">Không có ảnh</span>}</td><td>{statusTag(row.type)}</td><td className="admin-primary-cell">{row.title || row.movieId || row.link || '-'}</td><td>{date(row.createdAt)}</td><td>{statusTag(row.status)}</td><td className="admin-muted-cell">-</td></tr>;
    if (kind === 'news') return <tr key={row.id}><td>{row.image ? <img src={row.image} className="admin-thumb admin-banner-thumb" alt="" /> : <span className="admin-muted-cell">Không có ảnh</span>}</td><td className="admin-primary-cell"><div className="fw-bold">{row.title}</div><div className="text-muted small">{row.slug}</div></td><td>{statusTag(row.category || 'Tin tức')}</td><td>{row.author || '-'}</td><td>{date(row.publishDate)}</td><td className="admin-cell-number">{row.views || 0}</td><td>{statusTag(row.status || 'published')}</td></tr>;
    if (kind === 'promotions') return <tr key={row.id}><td>{row.image ? <img src={row.image} className="admin-thumb admin-banner-thumb" alt="" /> : <span className="admin-muted-cell">Không có ảnh</span>}</td><td className="admin-primary-cell">{row.title}</td><td className="admin-price-cell">{row.discount}{row.discountType === 'percentage' ? '%' : ' ₫'}</td><td>{date(row.validFrom)} - {date(row.validTo)}</td><td>{statusTag(row.status)}</td></tr>;
    if (kind === 'ticket-prices') return <tr key={row.id}><td>{row.seatType}</td><td>{row.dayType}</td><td>{row.screenType}</td><td className="admin-price-cell">{currency(row.price)}</td></tr>;
    if (kind === 'movies') return <tr key={row.id}><td>{row.poster ? <img src={row.poster} className="admin-thumb admin-movie-thumb" alt="" /> : <span className="admin-muted-cell">Không có ảnh</span>}</td><td className="admin-primary-cell"><div className="fw-bold">{row.title}</div><div className="text-muted small">{row.englishTitle}</div></td><td>{(row.genreIds || []).join(', ') || '-'}</td><td>{row.duration} phút</td><td>{date(row.releaseDate)}</td><td>{statusTag(row.status)}</td><td className="admin-table-actions"><Button size="small" danger onClick={() => onDelete(row.id)}>Xóa</Button></td></tr>;
    if (kind === 'genres') return <tr key={row.id}><td className="admin-primary-cell">{row.name}</td><td>{row.slug}</td><td>{row.description || '-'}</td></tr>;
    if (kind === 'theaters') return <tr key={row.id}><td className="admin-primary-cell">{row.name}</td><td className="admin-clamp-cell">{row.address}</td><td>{row.city}</td><td>{row.phone || '-'}</td><td>{statusTag(row.status)}</td><td className="admin-table-actions"><Button size="small" danger onClick={() => onDelete(row.id)}>Xóa</Button></td></tr>;
    if (kind === 'rooms') return <tr key={row.id}><td className="admin-primary-cell">{row.name}</td><td>{row.theaterId}</td><td>{row.type || row.screenType}</td><td className="admin-cell-number">{row.rows}</td><td className="admin-cell-number">{row.seatsPerRow}</td><td className="admin-cell-number">{row.totalSeats}</td><td>{statusTag(row.status)}</td><td className="admin-table-actions"><Button size="small" danger onClick={() => onDelete(row.id)}>Xóa</Button></td></tr>;
    if (kind === 'showtimes') return <tr key={row.id}><td className="admin-primary-cell">{row.movieTitle || row.movieId}</td><td>{row.theaterName || row.theaterId}</td><td>{row.screenName || row.screenId}</td><td>{date(row.date)} <strong>{time(row.time)}</strong></td><td>{row.format} - {row.language}</td><td className="admin-price-cell">{currency(row.price)}</td><td className="admin-cell-number">{row.availableSeats}</td><td>{statusTag(row.status)}</td><td className="admin-table-actions"><Button size="small" danger onClick={() => onDelete(row.id)}>Xóa</Button></td></tr>;
    if (kind === 'bookings') return <tr key={row.id}><td className="admin-primary-cell">{row.bookingCode}</td><td>{row.userId || '-'}</td><td>{row.movieTitle || '-'}</td><td>{date(row.showDate)} <strong>{time(row.showTime)}</strong></td><td>{(row.seatIds || row.seats || []).join(', ')}</td><td className="admin-price-cell">{currency(row.totalPrice)}</td><td>{statusTag(row.paymentStatus)}</td><td>{statusTag(row.bookingStatus)}</td><td>{date(row.bookingDate)}</td><td className="admin-table-actions"><Link className="btn btn-primary btn-sm" to={`/admin/bookings/${row.id}`}>Chi tiết</Link></td></tr>;
    if (kind === 'users') return <tr key={row.id}><td className="admin-primary-cell">{row.fullName || `${row.firstName || ''} ${row.lastName || ''}`}</td><td>{row.email}</td><td>{row.phone || '-'}</td><td>{statusTag(row.role)}</td><td>{row.membershipLevel || '-'}</td><td>{statusTag(row.status)}</td></tr>;
    return null;
};

type CreateFieldContext = {
    movies: Movie[];
    theaters: Theater[];
    screens: Screen[];
    selectedTheaterId: number | null;
    setSelectedTheaterId: (id: number | null) => void;
    form: ReturnType<typeof Form.useForm>[0];
};

const defaultFormValues = (kind: Kind) => {
    if (kind === 'banners') return { type: 'event', displayOrder: 0, status: 'active' };
    if (kind === 'news') return { category: 'Tin tức', author: 'Admin', publishDate: dayjs(), status: 'published', views: 0 };
    if (kind === 'promotions') return { discountType: 'percentage', discount: 10, validFrom: dayjs(), validTo: dayjs().add(30, 'day'), status: 'active' };
    if (kind === 'movies') return { status: 'coming-soon', rating: 'T13', language: 'Phụ đề Việt', duration: 120, releaseDate: dayjs() };
    if (kind === 'genres') return {};
    if (kind === 'theaters') return { status: 'active', facilities: ['2D'] };
    if (kind === 'rooms') return { type: '2D', rows: 10, seatsPerRow: 12, totalSeats: 120, status: 'active' };
    if (kind === 'showtimes') return { date: dayjs(), time: dayjs().add(1, 'hour'), format: '2D', language: 'Phụ đề Việt', price: 80000, totalSeats: 120, availableSeats: 120, status: 'UPCOMING' };
    return {};
};

const buildCreatePayload = (kind: Kind, values: Row) => {
    const payload = { ...values };
    ['date', 'releaseDate'].forEach(field => {
        if (payload[field]?.format) payload[field] = payload[field].format('YYYY-MM-DD');
    });
    ['time'].forEach(field => {
        if (payload[field]?.format) payload[field] = payload[field].format('HH:mm');
    });
    ['publishDate', 'validFrom', 'validTo'].forEach(field => {
        if (payload[field]?.format) payload[field] = payload[field].format('YYYY-MM-DDTHH:mm:ss');
    });
    if (kind === 'movies' && typeof payload.castText === 'string') {
        payload.cast = payload.castText.split(',').map((item: string) => item.trim()).filter(Boolean);
        delete payload.castText;
    }
    if (kind === 'theaters' && typeof payload.facilitiesText === 'string') {
        payload.facilities = payload.facilitiesText.split(',').map((item: string) => item.trim()).filter(Boolean);
        delete payload.facilitiesText;
    }
    return payload;
};

const createResource = async (kind: Kind, payload: Row) => {
    if (kind === 'banners') return (await bannersApi.create(payload as any)).data;
    if (kind === 'news') return (await newsApi.create(payload as any)).data;
    if (kind === 'promotions') return (await promotionsApi.create(payload as any)).data;
    if (kind === 'movies') return (await moviesApi.create(payload as any)).data;
    if (kind === 'genres') return (await genresApi.create(payload as any)).data;
    if (kind === 'theaters') return (await theatersApi.create(payload as any)).data;
    if (kind === 'rooms') return (await screensApi.create(payload as any)).data;
    if (kind === 'showtimes') return (await showtimesApi.create(payload as any)).data;
    return null;
};

const renderText = (name: string, label: string, required = true, props: Record<string, any> = {}) => (
    <Form.Item name={name} label={label} rules={required ? [{ required: true, message: `Nhập ${label.toLowerCase()}` }] : undefined}>
        <Input placeholder={label} {...props} />
    </Form.Item>
);

const renderTextarea = (name: string, label: string, required = true) => (
    <Form.Item name={name} label={label} className="admin-modal-full" rules={required ? [{ required: true, message: `Nhập ${label.toLowerCase()}` }] : undefined}>
        <Input.TextArea rows={4} placeholder={label} />
    </Form.Item>
);

const renderCreateFields = (kind: Kind, ctx: CreateFieldContext) => {
    if (kind === 'banners') {
        return (
            <>
                <Form.Item name="type" label="Loại banner" rules={[{ required: true, message: 'Chọn loại banner' }]}>
                    <Select placeholder="Chọn loại banner" options={[{ value: 'event', label: 'Sự kiện' }, { value: 'movie', label: 'Phim' }]} />
                </Form.Item>
                <Form.Item name="movieId" label="Phim">
                    <Select allowClear showSearch placeholder="Chọn nếu là banner phim" optionFilterProp="label" options={ctx.movies.map(movie => ({ value: movie.id, label: movie.title }))} />
                </Form.Item>
                {renderText('title', 'Tiêu đề', false)}
                {renderText('imageUrl', 'URL hình ảnh', false)}
                {renderText('link', 'Liên kết', false)}
                <Form.Item name="displayOrder" label="Thứ tự"><InputNumber min={0} placeholder="0" /></Form.Item>
                <Form.Item name="status" label="Trạng thái"><Select placeholder="Chọn trạng thái" options={[{ value: 'active', label: 'Hiện' }, { value: 'inactive', label: 'Ẩn' }]} /></Form.Item>
            </>
        );
    }

    if (kind === 'news') {
        return (
            <>
                {renderText('title', 'Tiêu đề')}
                {renderText('slug', 'Slug')}
                {renderText('category', 'Danh mục')}
                {renderText('author', 'Tác giả', false)}
                {renderText('imageUrl', 'URL hình ảnh', false)}
                <Form.Item name="publishDate" label="Ngày đăng"><DatePicker showTime format="DD/MM/YYYY HH:mm" placeholder="Chọn ngày đăng" /></Form.Item>
                <Form.Item name="status" label="Trạng thái"><Select placeholder="Chọn trạng thái" options={[{ value: 'published', label: 'Đã đăng' }, { value: 'draft', label: 'Nháp' }, { value: 'hidden', label: 'Ẩn' }]} /></Form.Item>
                {renderTextarea('summary', 'Tóm tắt', false)}
                {renderTextarea('content', 'Nội dung')}
            </>
        );
    }

    if (kind === 'promotions') {
        return (
            <>
                {renderText('title', 'Tiêu đề')}
                <Form.Item name="discount" label="Giảm giá"><InputNumber min={0} placeholder="Nhập mức giảm" /></Form.Item>
                <Form.Item name="discountType" label="Loại giảm giá"><Select placeholder="Chọn loại giảm" options={[{ value: 'percentage', label: 'Phần trăm' }, { value: 'fixed', label: 'Số tiền' }]} /></Form.Item>
                <Form.Item name="validFrom" label="Từ ngày"><DatePicker showTime format="DD/MM/YYYY HH:mm" placeholder="Ngày bắt đầu" /></Form.Item>
                <Form.Item name="validTo" label="Đến ngày"><DatePicker showTime format="DD/MM/YYYY HH:mm" placeholder="Ngày kết thúc" /></Form.Item>
                {renderText('imageUrl', 'URL hình ảnh', false)}
                <Form.Item name="status" label="Trạng thái"><Select placeholder="Chọn trạng thái" options={[{ value: 'active', label: 'Active' }, { value: 'inactive', label: 'Inactive' }, { value: 'expired', label: 'Expired' }]} /></Form.Item>
                {renderTextarea('description', 'Mô tả')}
                {renderTextarea('terms', 'Điều kiện', false)}
            </>
        );
    }

    if (kind === 'movies') {
        return (
            <>
                {renderText('title', 'Tên phim')}
                {renderText('englishTitle', 'Tên tiếng Anh', false)}
                {renderText('director', 'Đạo diễn')}
                {renderText('castText', 'Diễn viên', false, { placeholder: 'Cách nhau bằng dấu phẩy' })}
                <Form.Item name="genreIds" label="Thể loại" rules={[{ required: true, message: 'Nhập ít nhất một ID thể loại' }]}>
                    <Select mode="tags" placeholder="Nhập ID thể loại, ví dụ 1" />
                </Form.Item>
                <Form.Item name="duration" label="Thời lượng"><InputNumber min={1} placeholder="Số phút" /></Form.Item>
                <Form.Item name="releaseDate" label="Ngày phát hành"><DatePicker format="DD/MM/YYYY" placeholder="Chọn ngày phát hành" /></Form.Item>
                <Form.Item name="rating" label="Kiểm duyệt"><Select placeholder="Chọn nhãn kiểm duyệt" options={['P', 'K', 'T13', 'T16', 'T18', 'C'].map(value => ({ value, label: value }))} /></Form.Item>
                {renderText('language', 'Ngôn ngữ')}
                {renderText('posterUrl', 'URL poster')}
                {renderText('bannerUrl', 'URL banner', false)}
                {renderText('logoUrl', 'URL logo', false)}
                {renderText('trailerUrl', 'URL trailer', false)}
                <Form.Item name="status" label="Trạng thái"><Select placeholder="Chọn trạng thái" options={[{ value: 'now-showing', label: 'Đang chiếu' }, { value: 'coming-soon', label: 'Sắp chiếu' }, { value: 'ended', label: 'Đã kết thúc' }]} /></Form.Item>
                {renderTextarea('description', 'Mô tả')}
            </>
        );
    }

    if (kind === 'genres') {
        return <>{renderText('name', 'Tên thể loại')}{renderText('slug', 'Slug')}{renderTextarea('description', 'Mô tả', false)}</>;
    }

    if (kind === 'theaters') {
        return (
            <>
                {renderText('name', 'Tên rạp')}
                {renderText('city', 'Thành phố')}
                {renderText('phone', 'Điện thoại')}
                {renderText('facilitiesText', 'Tiện ích', false, { placeholder: 'IMAX, 4DX, Parking' })}
                <Form.Item name="status" label="Trạng thái"><Select placeholder="Chọn trạng thái" options={[{ value: 'active', label: 'Active' }, { value: 'inactive', label: 'Inactive' }]} /></Form.Item>
                {renderTextarea('address', 'Địa chỉ')}
            </>
        );
    }

    if (kind === 'rooms') {
        return (
            <>
                <Form.Item name="theaterId" label="Rạp" rules={[{ required: true, message: 'Chọn rạp' }]}>
                    <Select showSearch placeholder="Chọn rạp" optionFilterProp="label" options={ctx.theaters.map(theater => ({ value: theater.id, label: theater.name }))} />
                </Form.Item>
                {renderText('name', 'Tên phòng')}
                <Form.Item name="type" label="Loại phòng"><Select placeholder="Chọn loại phòng" options={['2D', '3D', 'IMAX', '4DX'].map(value => ({ value, label: value }))} /></Form.Item>
                <Form.Item name="rows" label="Số hàng"><InputNumber min={1} placeholder="Số hàng" /></Form.Item>
                <Form.Item name="seatsPerRow" label="Ghế mỗi hàng"><InputNumber min={1} placeholder="Ghế mỗi hàng" /></Form.Item>
                <Form.Item name="totalSeats" label="Tổng ghế"><InputNumber min={1} placeholder="Tổng ghế" /></Form.Item>
                <Form.Item name="status" label="Trạng thái"><Select placeholder="Chọn trạng thái" options={[{ value: 'active', label: 'Active' }, { value: 'inactive', label: 'Inactive' }]} /></Form.Item>
            </>
        );
    }

    if (kind === 'showtimes') {
        return (
            <>
                <Form.Item name="movieId" label="Phim" rules={[{ required: true, message: 'Chọn phim' }]}><Select showSearch placeholder="Chọn phim" optionFilterProp="label" options={ctx.movies.map(movie => ({ value: movie.id, label: movie.title }))} /></Form.Item>
                <Form.Item name="theaterId" label="Rạp" rules={[{ required: true, message: 'Chọn rạp' }]}><Select showSearch placeholder="Chọn rạp" optionFilterProp="label" options={ctx.theaters.map(theater => ({ value: theater.id, label: theater.name }))} onChange={(value) => { ctx.setSelectedTheaterId(value); ctx.form.setFieldValue('screenId', undefined); }} /></Form.Item>
                <Form.Item name="screenId" label="Phòng chiếu" rules={[{ required: true, message: 'Chọn phòng' }]}><Select showSearch placeholder="Chọn phòng" optionFilterProp="label" options={ctx.screens.filter(screen => !ctx.selectedTheaterId || screen.theaterId === ctx.selectedTheaterId).map(screen => ({ value: screen.id, label: `${screen.name} - ${screen.type || screen.screenType}` }))} /></Form.Item>
                <Form.Item name="date" label="Ngày chiếu" rules={[{ required: true, message: 'Chọn ngày' }]}><DatePicker format="DD/MM/YYYY" /></Form.Item>
                <Form.Item name="time" label="Giờ chiếu" rules={[{ required: true, message: 'Chọn giờ' }]}><TimePicker format="HH:mm" minuteStep={5} /></Form.Item>
                <Form.Item name="format" label="Định dạng"><Select placeholder="Chọn định dạng" options={['2D', '3D', 'IMAX', '4DX'].map(value => ({ value, label: value }))} /></Form.Item>
                <Form.Item name="language" label="Ngôn ngữ"><Select placeholder="Chọn ngôn ngữ" options={['Phụ đề Việt', 'Lồng tiếng', 'Phụ đề Anh'].map(value => ({ value, label: value }))} /></Form.Item>
                <Form.Item name="price" label="Giá vé"><InputNumber min={0} step={10000} placeholder="Giá vé" /></Form.Item>
                <Form.Item name="totalSeats" label="Tổng ghế"><InputNumber min={1} placeholder="Tổng ghế" /></Form.Item>
                <Form.Item name="availableSeats" label="Ghế trống"><InputNumber min={0} placeholder="Ghế trống" /></Form.Item>
                <Form.Item name="status" label="Trạng thái"><Select placeholder="Chọn trạng thái" options={[{ value: 'UPCOMING', label: 'Sắp chiếu' }, { value: 'NOW_SHOWING', label: 'Đang chiếu' }, { value: 'SOLD_OUT', label: 'Hết vé' }, { value: 'CANCELLED', label: 'Đã hủy' }]} /></Form.Item>
            </>
        );
    }

    return null;
};

const ReportsView = () => {
    const [stats, setStats] = useState<any>(null);

    useEffect(() => {
        axiosInstance.get('/admin/stats').then(response => setStats(response.data)).catch(() => setStats(null));
    }, []);

    return (
        <>
            <div className="stats-row">
                <div className="stats-card stats-card-green"><div className="stat-label">Tổng doanh thu</div><div className="stat-value">{currency(stats?.totalRevenue)}</div></div>
                <div className="stats-card stats-card-blue"><div className="stat-label">Tổng đơn hàng</div><div className="stat-value">{stats?.totalBookings || 0}</div></div>
                <div className="stats-card stats-card-gold"><div className="stat-label">Khách hàng</div><div className="stat-value">{stats?.totalUsers || 0}</div></div>
                <div className="stats-card stats-card-red"><div className="stat-label">Suất chiếu hoạt động</div><div className="stat-value">{stats?.activeShowtimes || 0}</div></div>
            </div>
            <div className="admin-card admin-table-card">
                <div className="admin-card-header"><div className="admin-card-title">Báo cáo chi tiết</div></div>
                <div className="admin-card-body admin-empty-state">Backend REST hiện mới có số liệu tổng quan. Bảng doanh thu theo phim/rạp sẽ cần endpoint report chi tiết.</div>
            </div>
        </>
    );
};

export default AdminResourcePage;
