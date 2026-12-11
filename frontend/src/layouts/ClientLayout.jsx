import { Link, NavLink, Outlet } from 'react-router-dom';
import { Icon } from '../components/ui.jsx';
import { useCart } from '../store/CartContext.jsx';
export default function ClientLayout() {
  const { count } = useCart();
  return <><header className="site-header"><Link className="brand" to="/">desk<span>supply</span><i>®</i></Link><nav aria-label="Điều hướng cửa hàng"><NavLink to="/products">Sản phẩm</NavLink><NavLink to="/orders">Đơn của tôi</NavLink></nav><div className="header-actions"><Link className="admin-link" to="/admin">Quản trị <Icon size={15} /></Link><Link className="cart-link" to="/cart"><Icon name="cart" /><span>Giỏ hàng</span><b>{count}</b></Link></div></header>
    <main className="client-main"><Outlet /></main><footer className="site-footer"><Link className="brand" to="/">desk<span>supply</span></Link><p>Những điều nhỏ, cho một góc làm việc tốt hơn.</p><small>Phụ kiện máy tính · TP. Hồ Chí Minh</small></footer></>;
}
