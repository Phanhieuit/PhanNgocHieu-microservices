import { useEffect, useState } from 'react';
import { Link, useLocation, useParams } from 'react-router-dom';
import { orderService } from '../../services/orderService.js';
import { errorMessage } from '../../services/api.js';
import { dateTime, Empty, ErrorBox, Icon, Loading, money, OrderLines, Status } from '../../components/ui.jsx';
export function OrderDetail() {
  const { id } = useParams(), location = useLocation();
  const [order, setOrder] = useState(null), [error, setError] = useState('');
  useEffect(() => { let active = true; setOrder(null); setError(''); orderService.getById(id).then(o => { if (active) setOrder(o); }).catch(e => { if (active) setError(errorMessage(e)); }); return () => { active = false; }; }, [id]);
  if (error) return <ErrorBox message={error} />;
  if (!order) return <Loading />;
  return <><div className="page-heading">{location.state?.created && <div className="success-note" role="status"><Icon name="check" /> Đặt hàng thành công. Cảm ơn bạn đã chọn Desk Supply!</div>}<span className="eyebrow">THÔNG TIN ĐƠN HÀNG</span><h1>Đơn hàng #{order.id}</h1><p>{dateTime(order.createdAt)} <Status value={order.status} /></p><p>Kết quả giữ kho: <Status value={order.inventoryStatus || 'PENDING'} /> {order.inventoryMessage}</p></div><div className="panel"><div className="order-customer"><div><small>KHÁCH HÀNG</small><h3>{order.customerName}</h3><p>{order.customerPhone || '—'}</p></div><div><small>ĐỊA CHỈ NHẬN HÀNG</small><p>{order.shippingAddress || '—'}</p></div></div><OrderLines items={order.items} /><div className="order-total">Tổng thanh toán <strong>{money(order.totalAmount)}</strong></div></div><Link className="button" to="/products">Tiếp tục mua sắm <Icon /></Link></>;
}
export function OrderHistory() {
  const [rows, setRows] = useState(null), [error, setError] = useState('');
  useEffect(() => {
    let ids; try { ids = JSON.parse(localStorage.getItem('desk-supply-orders') || '[]'); } catch { ids = []; }
    if (!Array.isArray(ids)) ids = [];
    let active = true;
    Promise.allSettled(ids.filter(Number.isSafeInteger).map(id => orderService.getById(id))).then(results => {
      if (!active) return;
      setRows(results.filter(r => r.status === 'fulfilled').map(r => r.value));
      const failure = results.find(r => r.status === 'rejected' && r.reason.response?.status !== 404);
      if (failure) setError(errorMessage(failure.reason));
    });
    return () => { active = false; };
  }, []);
  return <><div className="page-heading"><span className="eyebrow">MUA SẮM CÙNG DESK SUPPLY</span><h1>Đơn hàng của tôi</h1><p>Các đơn được đặt từ trình duyệt này.</p></div>{error && <ErrorBox message={error} />}{!rows ? <Loading /> : !rows.length ? <Empty title="Chưa có đơn hàng" to="/products">Đơn hàng của bạn sẽ xuất hiện tại đây sau khi đặt thành công.</Empty> : <div className="panel table-scroll"><table><thead><tr><th>Đơn hàng</th><th>Ngày tạo</th><th>Trạng thái</th><th>Tổng tiền</th><th /></tr></thead><tbody>{rows.map(o => <tr key={o.id}><td>#{o.id}</td><td>{dateTime(o.createdAt)}</td><td><Status value={o.status} /></td><td>{money(o.totalAmount)}</td><td><Link to={`/orders/${o.id}`}>Xem chi tiết →</Link></td></tr>)}</tbody></table></div>}</>;
}
