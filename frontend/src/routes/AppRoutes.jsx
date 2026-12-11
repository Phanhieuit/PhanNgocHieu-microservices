import { Link, Route, Routes } from 'react-router-dom';
import ClientLayout from '../layouts/ClientLayout.jsx';
import AdminLayout from '../layouts/AdminLayout.jsx';
import Catalog from '../pages/client/Catalog.jsx';
import ProductDetail from '../pages/client/ProductDetail.jsx';
import Cart from '../pages/client/Cart.jsx';
import { OrderDetail, OrderHistory } from '../pages/client/Orders.jsx';
import Dashboard from '../pages/admin/Dashboard.jsx';
import ResourcePage from '../pages/admin/ResourcePage.jsx';
export default function AppRoutes() {
  return <Routes><Route element={<ClientLayout />}><Route index element={<Catalog home />} /><Route path="products" element={<Catalog />} /><Route path="products/:id" element={<ProductDetail />} /><Route path="cart" element={<Cart />} /><Route path="orders" element={<OrderHistory />} /><Route path="orders/:id" element={<OrderDetail />} /><Route path="*" element={<div className="empty-state"><h1>Trang không tồn tại</h1><Link to="/">Về trang chủ →</Link></div>} /></Route><Route path="admin" element={<AdminLayout />}><Route index element={<Dashboard />} /><Route path=":resource" element={<ResourcePage />} /></Route></Routes>;
}
