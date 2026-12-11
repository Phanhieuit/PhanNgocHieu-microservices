import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { productService } from '../../services/productService.js';
import { orderService } from '../../services/orderService.js';
import { errorMessage } from '../../services/api.js';
import { Empty, ErrorBox, Icon, Loading, money, ProductArt } from '../../components/ui.jsx';
import { useCart } from '../../store/CartContext.jsx';
export default function Cart() {
  const cart = useCart(), navigate = useNavigate();
  const [products, setProducts] = useState({}), [loading, setLoading] = useState(true), [loadError, setLoadError] = useState(''), [error, setError] = useState(''), [errors, setErrors] = useState({}), [busy, setBusy] = useState(false);
  const [customer, setCustomer] = useState({ customerName: '', customerPhone: '', shippingAddress: '' });
  const productIds = cart.items.map(i => i.productId).join(',');
  useEffect(() => {
    let active = true; setLoading(true); setLoadError('');
    Promise.all(cart.items.map(i => productService.getById(i.productId))).then(rows => { if (active) setProducts(Object.fromEntries(rows.map(p => [p.id, p]))); }).catch(e => { if (active) setLoadError(errorMessage(e) + ' Bạn có thể xóa sản phẩm không còn bán rồi thử lại.'); }).finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  // Quantities change locally; only a changed product list requires another fetch.
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [productIds]);
  const total = cart.items.reduce((sum, i) => sum + Number(products[i.productId]?.price || 0) * i.quantity, 0);
  async function checkout(e) {
    e.preventDefault(); if (busy) return; setBusy(true); setError(''); setErrors({});
    try {
      const order = await orderService.create({ ...customer, items: cart.items.map(({ productId, quantity }) => ({ productId, quantity })) });
      try { const ids = JSON.parse(localStorage.getItem('desk-supply-orders') || '[]'); localStorage.setItem('desk-supply-orders', JSON.stringify([order.id, ...(Array.isArray(ids) ? ids : [])].slice(0, 50))); } catch { /* Confirmation is still available by URL. */ }
      cart.clear(); navigate(`/orders/${order.id}`, { state: { created: true } });
    } catch (err) { setError(errorMessage(err)); setErrors(err.response?.data?.errors || {}); } finally { setBusy(false); }
  }
  if (!cart.items.length) return <Empty title="Giỏ hàng đang trống" to="/products">Chọn một vài món đồ cho góc làm việc của bạn.</Empty>;
  return <><div className="page-heading"><span className="eyebrow">SẮP HOÀN TẤT RỒI</span><h1>Giỏ hàng của bạn <span className="count-pill">{cart.count}</span></h1></div><div className="checkout-grid"><section className="cart-items">{loading && <Loading />}{loadError && <ErrorBox message={loadError} />}{cart.items.map(item => <div className="cart-row" key={item.productId}><Link to={`/products/${item.productId}`} className="cart-art"><ProductArt name={products[item.productId]?.name} /></Link><div className="cart-row-name"><Link to={`/products/${item.productId}`}>{products[item.productId]?.name || `Sản phẩm #${item.productId}`}</Link><small>{products[item.productId] ? money(products[item.productId].price) : 'Chưa lấy được giá'}</small><button className="text-button muted" onClick={() => cart.remove(item.productId)} disabled={busy}>Xóa khỏi giỏ</button></div><label className="sr-only" htmlFor={`qty-${item.productId}`}>Số lượng sản phẩm #{item.productId}</label><input id={`qty-${item.productId}`} className="qty" type="number" min="1" max="10000" value={item.quantity} disabled={busy} onChange={e => cart.update(item.productId, Number(e.target.value))} /><strong>{products[item.productId] ? money(products[item.productId].price * item.quantity) : '—'}</strong></div>)}<Link className="text-button" to="/products">← Tiếp tục mua sắm</Link></section>
    <form className="checkout-summary panel" onSubmit={checkout}><h2>Thông tin đặt hàng</h2>{[['customerName', 'Họ và tên', 'text', 150], ['customerPhone', 'Số điện thoại', 'tel', 20], ['shippingAddress', 'Địa chỉ nhận hàng', 'text', 300]].map(([key, label, type, max]) => <label className="field" key={key}><span>{label} <b>*</b></span><input required type={type} maxLength={max} value={customer[key]} disabled={busy} onChange={e => setCustomer(old => ({ ...old, [key]: e.target.value }))} />{errors[key] && <small className="field-error">{errors[key]}</small>}</label>)}<div className="summary-total"><span>Tổng tiền dự kiến</span><strong>{money(total)}</strong></div><p className="subtle">Đơn hàng sẽ sử dụng giá hiện tại của sản phẩm tại thời điểm xác nhận.</p>{error && <ErrorBox message={error} />}<button className="button wide" disabled={busy || loading || !!loadError}>{busy ? 'Đang tạo đơn hàng…' : 'Xác nhận đặt hàng'} <Icon /></button></form></div></>;
}
