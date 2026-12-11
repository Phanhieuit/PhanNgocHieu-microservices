import { Link, NavLink, Outlet } from 'react-router-dom';
import { resources } from '../pages/admin/resources.js';
import { Icon } from '../components/ui.jsx';
export default function AdminLayout() {
  return <div className="admin-shell"><aside className="admin-sidebar"><Link className="brand" to="/">desk<span>supply</span><i>®</i></Link><span className="eyebrow">TRANG QUẢN TRỊ</span><nav aria-label="Điều hướng quản trị"><NavLink to="/admin" end><Icon name="grid" size={18} />Tổng quan</NavLink>{Object.entries(resources).map(([key, cfg]) => <NavLink key={key} to={`/admin/${key}`}><Icon name="box" size={18} />{cfg.title}</NavLink>)}</nav><Link className="back-store" to="/">← Về cửa hàng</Link><small>Quản lý cửa hàng của bạn.</small></aside><div className="admin-content"><header className="admin-topbar"><span>Không gian quản trị</span><Link to="/">Xem cửa hàng ↗</Link></header><main><Outlet /></main></div></div>;
}
