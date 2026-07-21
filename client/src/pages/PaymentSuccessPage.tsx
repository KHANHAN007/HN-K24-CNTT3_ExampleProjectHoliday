import { useEffect, useState } from 'react';
import { useNavigate, useLocation, useSearchParams } from 'react-router-dom';
import { Result, Button, Card, message, Space, Spin, Descriptions } from 'antd';
import { CheckCircleOutlined, HomeOutlined, UserOutlined, CloseCircleOutlined } from '@ant-design/icons';
import { ROUTES } from '@config';
import { vnpayApi, getVNPayMessage } from '@services/api/vnpay.api';
import TicketDisplay from '@components/Booking/TicketDisplay';
import '../styles/PaymentSuccessPage.css';

const PaymentSuccessPage = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const [searchParams] = useSearchParams();
  const [loading, setLoading] = useState(false);
  const [paymentResult, setPaymentResult] = useState<any>(location.state?.paymentResult);
  const [booking, setBooking] = useState<any>(location.state?.booking);

  useEffect(() => {
    // Nếu có query params từ VNPay callback, verify payment
    if (searchParams.toString() && !paymentResult) {
      verifyPayment();
    } else if (!booking && !paymentResult) {
      message.warning('Không tìm thấy thông tin đặt vé');
      navigate(ROUTES.HOME);
    }
  }, []);

  const verifyPayment = async () => {
    try {
      setLoading(true);
      const response = await vnpayApi.handleCallback(searchParams);
      const result = response.data;

      setPaymentResult(result);

      // Nếu thanh toán thành công, extract booking info
      if (result.success) {
        const bookingId = result.orderId?.split('_')[0];
        if (bookingId) {
          setBooking({
            id: parseInt(bookingId),
            bookingCode: result.orderId,
          });
        }
      }
    } catch (error) {
      console.error('Payment verification failed:', error);
      setPaymentResult({
        success: false,
        message: 'Không thể xác thực giao dịch',
      });
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="payment-success-page" style={{ padding: '100px 20px', textAlign: 'center' }}>
        <Spin size="large" />
        <p style={{ marginTop: 20, fontSize: 16 }}>Đang xác thực thanh toán...</p>
      </div>
    );
  }

  // Thanh toán thất bại
  if (paymentResult && !paymentResult.success) {
    return (
      <div className="payment-success-page">
        <div className="success-container">
          <Card className="success-card">
            <Result
              status="error"
              icon={<CloseCircleOutlined />}
              title="Thanh toán thất bại"
              subTitle={paymentResult.message || getVNPayMessage(paymentResult.responseCode)}
              extra={[
                <Space key="actions" size="middle">
                  <Button
                    type="primary"
                    size="large"
                    icon={<HomeOutlined />}
                    onClick={() => navigate(ROUTES.HOME)}
                  >
                    Về trang chủ
                  </Button>
                  <Button
                    size="large"
                    onClick={() => navigate(-1)}
                  >
                    Thử lại
                  </Button>
                </Space>,
              ]}
            />

            <Card style={{ marginTop: 24 }} title="Thông tin giao dịch">
              <Descriptions bordered column={1}>
                <Descriptions.Item label="Mã giao dịch">
                  {paymentResult.orderId || 'N/A'}
                </Descriptions.Item>
                <Descriptions.Item label="Số tiền">
                  {paymentResult.amount ? `${paymentResult.amount.toLocaleString('vi-VN')} đ` : 'N/A'}
                </Descriptions.Item>
                <Descriptions.Item label="Mã phản hồi">
                  {paymentResult.responseCode || 'N/A'}
                </Descriptions.Item>
                {paymentResult.transactionNo && (
                  <Descriptions.Item label="Mã giao dịch ngân hàng">
                    {paymentResult.transactionNo}
                  </Descriptions.Item>
                )}
                <Descriptions.Item label="Trạng thái">
                  <span style={{ color: '#ff4d4f', fontWeight: 'bold' }}>
                    ✗ Thất bại
                  </span>
                </Descriptions.Item>
                <Descriptions.Item label="Xác thực chữ ký">
                  {paymentResult.isValidSignature ? (
                    <span style={{ color: '#52c41a' }}>✓ Hợp lệ</span>
                  ) : (
                    <span style={{ color: '#ff4d4f' }}>✗ Không hợp lệ</span>
                  )}
                </Descriptions.Item>
              </Descriptions>
            </Card>

            <Card
              style={{ marginTop: 16, backgroundColor: '#fff2f0', borderColor: '#ffccc7' }}
              bodyStyle={{ padding: 16 }}
            >
              <p style={{ margin: 0, color: '#cf1322' }}>
                <strong>Lưu ý:</strong> {paymentResult.message || 'Giao dịch không thành công. Vui lòng thử lại hoặc sử dụng phương thức thanh toán khác.'}
              </p>
            </Card>
          </Card>
        </div>
      </div>
    );
  }

  if (!booking) {
    return null;
  }

  // Thanh toán thành công
  return (
    <div className="payment-success-page">
      <div className="success-container">
        <Card className="success-card">
          <Result
            status="success"
            icon={<CheckCircleOutlined />}
            title="Đặt vé thành công!"
            subTitle={`Mã đặt vé: ${booking.bookingCode}`}
            extra={[
              <Space key="actions" size="middle">
                <Button
                  type="default"
                  size="large"
                  icon={<HomeOutlined />}
                  onClick={() => navigate(ROUTES.HOME)}
                >
                  Về trang chủ
                </Button>
                <Button
                  type="primary"
                  size="large"
                  icon={<UserOutlined />}
                  onClick={() => navigate(ROUTES.PROFILE)}
                >
                  Xem vé của tôi
                </Button>
              </Space>,
            ]}
          />

          {/* Digital Ticket */}
          <div style={{ marginTop: 40 }}>
            <TicketDisplay bookingId={booking.id} />
          </div>

          {paymentResult && (
            <Card style={{ marginTop: 24, backgroundColor: '#e6f7ff', borderColor: '#91d5ff' }}>
              <div className="payment-info">
                <p style={{ margin: 0, color: '#096dd9', fontSize: 14 }}>
                  <strong>Thông tin thanh toán:</strong>
                  <br />
                  💳 Số tiền: {paymentResult.amount?.toLocaleString('vi-VN')} đ
                  <br />
                  📝 Mã giao dịch: {paymentResult.orderId}
                  {paymentResult.transactionNo && (
                    <>
                      <br />
                      🏦 Mã GD ngân hàng: {paymentResult.transactionNo}
                    </>
                  )}
                </p>
              </div>
            </Card>
          )}

          <Card style={{ marginTop: 24, backgroundColor: '#f6f8fa' }}>
            <div className="success-note">
              <p style={{ margin: 0, color: '#666' }}>
                📧 Email xác nhận đã được gửi đến địa chỉ email của bạn
                <br />
                🎫 Vui lòng đến rạp trước giờ chiếu 15 phút để làm thủ tục
                <br />
                ❌ Vé đã mua không thể đổi hoặc hoàn trả
              </p>
            </div>
          </Card>
        </Card>
      </div>
    </div>
  );
};

export default PaymentSuccessPage;
