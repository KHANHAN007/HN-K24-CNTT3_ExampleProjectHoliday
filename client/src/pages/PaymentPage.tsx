import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Card,
  Form,
  Radio,
  Button,
  Typography,
  Divider,
  Steps,
  message,
  Space,
} from 'antd';
import {
  CheckCircleOutlined,
  CheckCircleFilled,
  CreditCardOutlined,
  MobileOutlined,
  WalletOutlined,
} from '@ant-design/icons';
import { useBookingStore } from '@routes/stores';
import { bookingsApi } from '@services/api/bookings.api';
import { paymentsApi } from '@services/api/common.api';
import { seatLockApi, generateSessionId } from '@services/api/seatLock.api';
import { vnpayApi, getUserIpAddress } from '@services/api/vnpay.api';
import { formatCurrency } from '@utils';
import { PAYMENT_METHODS } from '@constants';
import { ROUTES } from '@config';
import dayjs from 'dayjs';
import '../styles/PaymentPage.css';

const { Title, Text } = Typography;
const { Step } = Steps;

const PaymentPage = () => {
  const navigate = useNavigate();
  const { getBookingData, clearBooking, selectedSeats, selectedShowtime } = useBookingStore();
  const bookingData = getBookingData();

  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const [selectedPayment, setSelectedPayment] = useState<string | null>(null);
  const [recalculating, setRecalculating] = useState(false);

  // Fix seats without price by recalculating from pricing API
  useEffect(() => {
    const fixSeatPrices = async () => {
      // Check if any seat is missing price
      const hasMissingPrice = bookingData.seats.some((s: any) => !s.price || s.price === 0);

      if (hasMissingPrice && bookingData.showtime) {
        setRecalculating(true);

        try {
          const { showtimesApi } = await import('@routes/services');
          const pricingRes = await showtimesApi.getPricing(bookingData.showtime.id);
          const pricing = pricingRes.data.prices;

          // Update seats with correct prices
          const updatedSeats = bookingData.seats.map((seat: any) => {
            let price = pricing.standard;
            if (seat.type === 'vip') price = pricing.vip;
            else if (seat.type === 'couple') price = pricing.couple;

            return { ...seat, price };
          });

          // Update store
          const { useBookingStore } = await import('@routes/stores');
          const store = useBookingStore.getState();
          updatedSeats.forEach((seat: any) => {
            store.removeSeat(seat.id);
            store.addSeat(seat);
          });

          message.success('Đã cập nhật giá vé');
          window.location.reload(); // Reload to reflect changes
        } catch (error) {
          console.error('Failed to recalculate prices:', error);
          message.error('Không thể tải giá vé. Vui lòng chọn lại ghế.');
          setTimeout(() => navigate(`/movies/${bookingData.movie?.id}`), 2000);
        } finally {
          setRecalculating(false);
        }
      }
    };

    fixSeatPrices();
  }, []);



  if (recalculating) {
    return (
      <div style={{ textAlign: 'center', padding: '100px 20px' }}>
        <Title level={3}>Đang cập nhật giá vé...</Title>
        <Text type="secondary">Vui lòng đợi trong giây lát</Text>
      </div>
    );
  }

  useEffect(() => {
    if (!bookingData.showtime || !bookingData.seats || bookingData.seats.length === 0) {
      message.warning('Vui lòng chọn ghế trước khi thanh toán');
      navigate(ROUTES.HOME);
    }
  }, [bookingData, navigate]);

  if (!bookingData.showtime || !bookingData.seats || bookingData.seats.length === 0) {
    return null;
  }

  const handlePayment = async (values: any) => {
    try {
      setLoading(true);

      // Validate total price
      if (!bookingData.totalPrice || bookingData.totalPrice <= 0) {
        message.error('Giá vé không hợp lệ. Vui lòng chọn lại ghế.');
        setLoading(false);
        navigate(`/movies/${bookingData.movie?.id}`);
        return;
      }

      const isOnlinePayment = values.paymentMethod === PAYMENT_METHODS.VNPAY;

      const bookingPayload = {
        showtimeId: bookingData.showtime!.id,
        seats: bookingData.seats.map((s: any) => s.id),
        totalPrice: bookingData.totalPrice,
        paymentMethod: values.paymentMethod,
        bookingStatus: (isOnlinePayment ? 'pending' : 'confirmed') as 'pending' | 'confirmed',
        paymentStatus: (isOnlinePayment ? 'pending' : 'completed') as 'pending' | 'completed',
        bookingDate: new Date().toISOString(),
        bookingCode: `BK${Date.now()}`,
      };

      const bookingRes = await bookingsApi.create(bookingPayload);
      const booking = bookingRes.data;

      // Handle VNPay payment
      if (values.paymentMethod === PAYMENT_METHODS.VNPAY) {
        try {
          const ipAddr = await getUserIpAddress();
          const vnpayRes = await vnpayApi.createPayment({
            bookingId: booking.id,
            amount: bookingData.totalPrice,
            orderInfo: `Thanh toan ve xem phim ${bookingData.movie?.title}`,
            ipAddr,
          });

          if (vnpayRes.data.success && vnpayRes.data.paymentUrl) {
            // Redirect to VNPay payment page
            window.location.href = vnpayRes.data.paymentUrl;
            return;
          } else {
            throw new Error('Failed to create VNPay payment URL');
          }
        } catch (vnpayError) {
          console.error('VNPay error:', vnpayError);
          message.error('Không thể kết nối đến cổng thanh toán VNPay');
          setLoading(false);
          return;
        }
      }

      // For other payment methods (offline/cash)
      const paymentPayload = {
        bookingId: booking.id,
        method: values.paymentMethod,
        amount: bookingData.totalPrice,
        status: 'completed' as const,
        transactionId: `TXN${Date.now()}`,
        paymentDate: new Date().toISOString(),
      };

      await paymentsApi.create(paymentPayload);

      // Release seat locks after successful booking
      try {
        await seatLockApi.unlockSeats({
          showtimeId: bookingData.showtime!.id,
          userSession: generateSessionId(),
        });
      } catch (unlockError) {
        console.error('Failed to release locks:', unlockError);
        // Don't fail the booking if unlock fails
      }

      message.success('Đặt vé thành công!');
      clearBooking();
      navigate(ROUTES.PAYMENT_SUCCESS, { state: { booking } });
    } catch (error) {
      console.error('Payment error:', error);
      message.error('Thanh toán thất bại. Vui lòng thử lại.');
    } finally {
      setLoading(false);
    }
  };

  const paymentOptions = [
    {
      value: PAYMENT_METHODS.VIETQR,
      label: 'VietQR',
      icon: <img src="https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/vietqr.png" alt="" />,
      description: 'Thanh toán qua VietQR',
    },
    {
      value: PAYMENT_METHODS.VNPAY,
      label: 'VNPay',
      icon: <img src="https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/Vnpay.png" alt="" />,
      description: 'Ví điện tử VNPay',
    },
    {
      value: PAYMENT_METHODS.VIETTEL_MONEY,
      label: 'Viettel Money',
      icon: <img src="https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/ViettelMoney.png" alt="" />,
      description: 'Ví Viettel Money',
    },
    {
      value: PAYMENT_METHODS.PAYOO,
      label: 'Payoo',
      icon: <img src="https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/Payoo.png" alt="" />,
      description: 'Thanh toán qua Payoo',
    },
  ];

  return (
    <div className="payment-container">
      <div className='information'>
        <Card className="booking-summary-card" style={{ padding: '0' }}>
          <span className='information-movie'>Thông tin phim</span>
          <div className="summary-section">
            <Text strong>Phim:</Text>
            <Text className='title'>{bookingData.movie?.title}</Text>
          </div>

          <div className='summary-col'>
            <div>
              <div className="summary-section">
                <Text strong>Ngày giờ chiếu</Text>
                <Text >
                  <span style={{ color: '#F97316', fontWeight: 'bold', fontSize: 14, fontFamily: 'montserrat, sans-serif' }}>{bookingData.showtime?.time}</span> - <span style={{ color: '#F8FAFC', fontWeight: '600' }}>
                    {bookingData.showtime?.date &&
                      dayjs(bookingData.showtime.date).format('DD/MM/YYYY')}
                  </span>
                </Text>
              </div>

              <div className="summary-section">
                <Text strong>Định dạng</Text>
                <Text style={{ color: '#F8FAFC', fontWeight: '600' }} >{bookingData.showtime?.format} - {bookingData.showtime?.language}</Text>
              </div>
            </div>

            <div>
              <div className="summary-section">
                <Text strong>Ghế</Text>
                <Text style={{ color: '#F8FAFC', fontWeight: 600 }}>
                  {bookingData.seats?.map((seat: any) => seat.id).join(', ')}
                </Text>
              </div>
              <div className="summary-section">
                <Text strong>Phòng chiếu</Text>
                <Text style={{ color: '#F8FAFC', fontWeight: 600 }}>
                  {bookingData.showtime?.screenId}
                </Text>
              </div>
            </div>
          </div>
        </Card>
        <Card className="booking-summary-card">
          <span className='information-movie'>Thông tin thanh toán</span>
          <div className='table-payInfo'>
            <div className='table-payInfo-row1'>
              <span>Danh mục</span>
              <span>Số lượng</span>
              <span>Tổng tiền</span>
            </div>
            <div className='table-payInfo-row2'>
              <span>Ghế [{bookingData.seats?.map((seat: any) => seat.id).join(', ')}]</span>
              <span>{bookingData.seats?.length}</span>
              <span>{new Intl.NumberFormat('vi-VN').format(
                bookingData.seats?.reduce((total: number, seat: any) => total + seat.price, 0) || 0
              )}đ</span>
            </div>
          </div>
        </Card>
      </div>

      <div>
        <Card className="payment-method-card">
          <span className='information-movie'>Phương thức thanh toán</span>
          <Form form={form} layout="vertical" onFinish={handlePayment}>
            <Form.Item
              name="paymentMethod"
              rules={[{ required: true, message: 'Vui lòng chọn phương thức thanh toán' }]}
            >
              <Radio.Group
                className="payment-options"
                onChange={(e) => setSelectedPayment(e.target.value)}
              >
                {paymentOptions.map((option) => (
                  <Radio.Button
                    key={option.value}
                    value={option.value}
                    className="payment-option"
                    onChange={(e) => setSelectedPayment(e.target.value)}
                  >
                    <div className="payment-option-content">
                      <div
                        className={`payment-check ${selectedPayment === option.value ? 'active' : ''
                          }`}
                      >
                        {selectedPayment === option.value && (
                          <div className="payment-check-icon" />
                        )}
                      </div>
                      <div className="payment-icon">{option.icon}</div>
                    </div>
                  </Radio.Button>
                ))}
              </Radio.Group>
            </Form.Item>
            <div style={{ padding: '0 0 12px 0' }}>
              <span style={{ fontWeight: '600' }}>Chi phí</span>
              <div style={{ paddingTop: 8, display: 'flex', justifyContent: 'space-between' }}>
                <span>Thanh toán</span>
                <strong>
                  {new Intl.NumberFormat('vi-VN').format(
                    bookingData.seats?.reduce(
                      (total: number, seat: any) => total + seat.price,
                      0
                    ) || 0
                  )}
                  đ
                </strong>
              </div>
              <div style={{ paddingTop: 8, display: 'flex', justifyContent: 'space-between' }}>
                <span>Phí</span>
                <strong>0đ</strong>
              </div>
              <div style={{ paddingTop: 8, display: 'flex', justifyContent: 'space-between' }}>
                <span>Tổng cộng</span>
                <strong>
                  {new Intl.NumberFormat('vi-VN').format(
                    bookingData.seats?.reduce(
                      (total: number, seat: any) => total + seat.price,
                      0
                    ) || 0
                  )}
                  đ
                </strong>
              </div>
            </div>


            <Form.Item>
              <div className='btn-payment'>
                <Button
                  type="primary"
                  size="large"
                  htmlType="submit"
                  loading={loading}
                  className='btn-payment-button'>
                  Thanh toán
                </Button>
                <Button size="large" onClick={() => navigate(-1)} className='btn-payment-back'>
                  Quay lại
                </Button>
              </div>
            </Form.Item>
          </Form>
        </Card>
      </div>

    </div >
  );
};

export default PaymentPage;
