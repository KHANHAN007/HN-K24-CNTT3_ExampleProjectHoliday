import { Layout, Row, Col, Space, Typography } from 'antd';
import {
  FacebookOutlined,
  YoutubeOutlined,
  InstagramOutlined,
  PhoneOutlined,
  MailOutlined,
  EnvironmentOutlined,
} from '@ant-design/icons';
import { Link } from 'react-router-dom';
import { APP_CONFIG, ROUTES } from '@config';
import '../../styles/Footer.css';

const { Footer: AntFooter } = Layout;
// const { Title, Text, Paragraph } = Typography;

const Footer = () => {
  return (
    <AntFooter className="app-footer">
      <div className="footer-container">
        <div className='footer-link'>
          <span className='footer-link-item'>Chính sách</span>
          <span className='footer-link-item'>Lịch chiếu</span>
          <span className='footer-link-item'>Tin tức</span>
          <span className='footer-link-item'>Giá vé</span>
          <span className='footer-link-item'>Hỏi đáp</span>
          <span className='footer-link-item'>Liên hệ</span>
        </div>
        <div className='footer-logo'>
          <div className='footer-logo-social'>
            <a href="https://www.facebook.com/chieuphimquocgiavn/?locale=vi_VN" target="_blank" className='logo-social'><i className="fa-brands fa-square-facebook" style={{ color: "#3A569E", fontSize: "30px", lineHeight: '0.7' }}></i></a>
            <a href="https://oa.zalo.me/ttcpqg" target='_blank'><img src="https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/zalo.png" alt="" style={{ width: '27px' }} /></a>
            <a href="https://www.youtube.com/@TrungtamChieuphimQuocgiaNCC" target="_blank"><i className="fa-brands fa-youtube" style={{ color: "#FF0000", fontSize: "34px", lineHeight: '0.7' }}></i></a>
          </div>
          <div className='platfromDownload'>
            <a href="https://play.google.com/store/apps/details?id=vn.com.chieuphimquocgia.app&hl=en_US" target="_blank" style={{ display: 'flex', alignContent: 'center', justifyContent: 'center' }}><img src="https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/googleplay.png" alt="Google Play" style={{ width: '120px' }} /></a>
            <a href="https://apps.apple.com/vn/app/chi%E1%BA%BFu-phim-qu%E1%BB%91c-gia-ncc/id6446946150" target="_blank" style={{ display: 'flex', alignContent: 'center', justifyContent: 'center' }}><img src="https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/appstore.png" alt="App Store" style={{ width: '115px' }} /></a>
            <img src="https://pub-2507ca1afc7f4c76ae691d1351eca66e.r2.dev/bocongthuong.png" alt="" style={{ width: '120px' }} />
          </div>
        </div>
        <div className='footer-contact'>
          <span>Cơ quan chủ quản: BỘ VĂN HÓA, THỂ THAO VÀ DU LỊCH </span>
          <span>Bản quyền thuộc Trung tâm Chiếu phim Quốc gia. </span>
          <span>Giấy phép số: 224/GP- TTĐT ngày 31/8/2010 - Chịu trách nhiệm: Vũ Đức Tùng – Giám đốc. </span>
          <span>Địa chỉ: 87 Láng Hạ, Quận Ba Đình, Tp. Hà Nội - Điện thoại: 024.35141791</span>
          <span> © 2023 By NCC - All rights reserved.</span>
        </div>
      </div>
    </AntFooter>
  );
};

export default Footer;
