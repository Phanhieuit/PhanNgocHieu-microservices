import { useState } from 'react';
import { Link } from 'react-router-dom';
export const money = value => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND', maximumFractionDigits: 2 }).format(Number(value || 0));
export const dateTime = value => value ? new Intl.DateTimeFormat('vi-VN', { dateStyle: 'medium', timeStyle: 'short' }).format(new Date(value)) : '—';
export const statuses = { PENDING: 'Chờ xác nhận', CONFIRMED: 'Đã xác nhận', SHIPPING: 'Đang giao', COMPLETED: 'Hoàn tất', CANCELLED: 'Đã hủy' };
export function Status({ value }) { return <span className={`status status-${value}`}>{statuses[value] || value}</span>; }
export function Icon({ name = 'arrow', size = 20 }) {
  const paths = { cart: 'M3 3h2l3 12h10l3-8H6M9 20h.01M18 20h.01', arrow: 'M4 12h16m-6-6 6 6-6 6', search: 'm21 21-5-5M18 10a8 8 0 1 1-16 0 8 8 0 0 1 16 0', plus: 'M12 5v14M5 12h14', close: 'm6 6 12 12M6 18 18 6', grid: 'M3 3h7v7H3zM14 3h7v7h-7zM3 14h7v7H3zM14 14h7v7h-7z', box: 'm3 7 9-4 9 4-9 4-9-4m0 0v10l9 4 9-4V7M12 11v10', check: 'm5 12 4 4L19 6' };
  return <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.65" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d={paths[name] || paths.arrow} /></svg>;
}
export function ProductArt({ name = '', className = '' }) {
  const n = name.toLowerCase();
  const keyboard = /keyboard|switch|bàn phím/.test(n), monitor = /monitor|màn hình|stand|giá đỡ/.test(n), mouse = /mouse|chuột/.test(n), headset = /headset|tai nghe/.test(n);
  return <svg className={`product-art ${className}`} viewBox="0 0 420 300" aria-label={`Minh họa ${name}`} role="img">
    <ellipse cx="213" cy="252" rx="127" ry="18" fill="#c7c6bf" opacity=".32" />
    {keyboard ? <g transform="translate(52 105) rotate(-8 158 52)"><rect x="0" y="0" width="316" height="126" rx="18" fill="#424743" /><rect x="4" y="0" width="308" height="115" rx="16" fill="#dfdfd7" />{Array.from({ length: 48 }, (_, i) => <rect key={i} x={15 + i % 12 * 24} y={14 + Math.floor(i / 12) * 22} width="19" height="17" rx="3" fill={i === 11 ? '#e26535' : '#f7f6ef'} stroke="#b9bcb4" strokeWidth=".5" />)}<rect x="95" y="102" width="122" height="7" rx="3" fill="#b6bab2" /></g>
      : monitor ? <g><rect x="64" y="51" width="292" height="177" rx="10" fill="#292e2b" /><rect x="73" y="60" width="274" height="154" rx="3" fill="#a4b1a0" /><path d="m73 192 94-95 67 70 52-48 61 73v22H73z" fill="#758b74" /><circle cx="287" cy="95" r="20" fill="#d4d7b8" /><path d="M192 228h36l5 25h-46z" fill="#b3b6ad" /><rect x="156" y="250" width="110" height="8" rx="4" fill="#7f887d" /></g>
      : mouse ? <g transform="rotate(-19 210 150)"><rect x="151" y="51" width="124" height="199" rx="60" fill="#4b534c" /><rect x="149" y="48" width="122" height="193" rx="59" fill="#d5d8cd" /><path d="M150 130h120M210 50v79" fill="none" stroke="#a3aca0" strokeWidth="2" /><rect x="203" y="77" width="14" height="34" rx="7" fill="#6e7c69" /><path d="M167 161c0 32 12 51 30 57" stroke="#eef0e7" strokeWidth="6" fill="none" strokeLinecap="round" /></g>
      : headset ? <g><path d="M121 173V134a89 89 0 0 1 178 0v39" fill="none" stroke="#39443c" strokeWidth="24" /><path d="M121 149v-17a89 89 0 0 1 178 0v17" fill="none" stroke="#b4c0ac" strokeWidth="17" /><rect x="99" y="142" width="50" height="94" rx="23" fill="#7c8f77" /><rect x="271" y="142" width="50" height="94" rx="23" fill="#7c8f77" /><path d="M288 226c-15 28-38 33-62 25" fill="none" stroke="#39443c" strokeWidth="8" /><rect x="201" y="243" width="40" height="12" rx="6" fill="#39443c" /></g>
      : <g transform="rotate(-12 210 150)"><rect x="105" y="83" width="213" height="133" rx="20" fill="#5b6b59" /><rect x="105" y="78" width="210" height="126" rx="18" fill="#b9c3b0" /><path d="M123 107h174M123 119h174M123 131h174" stroke="#9caa93" strokeWidth="2" /><rect x="252" y="175" width="38" height="7" rx="3" fill="#e16a3a" /><path d="M316 147h25q30 0 30-30V90" stroke="#424d41" strokeWidth="9" fill="none" /></g>}
  </svg>;
}
export function ProductVisual({ product }) {
  const [failed, setFailed] = useState(false);
  const src = product.images?.find(i => i.isPrimary)?.imageUrl || product.images?.[0]?.imageUrl;
  return src && !failed ? <img className="product-photo" src={src} alt={product.name} onError={() => setFailed(true)} /> : <ProductArt name={product.name} />;
}
export function Empty({ title, children, to, action }) { return <div className="empty-state"><Icon name="box" size={38} /><h2>{title}</h2><p>{children}</p>{to && <Link className="button" to={to}>{action || 'Xem sản phẩm'} <Icon /></Link>}</div>; }
export function ErrorBox({ message, retry }) { return <div className="error-box" role="alert">{message}{retry && <button type="button" className="text-button" onClick={retry}>Thử lại</button>}</div>; }
export function Loading() { return <div className="loading" role="status"><span />Đang tải dữ liệu…</div>; }
export function OrderLines({ items = [] }) { return <div className="table-scroll"><table><thead><tr><th>Sản phẩm</th><th>Số lượng</th><th>Đơn giá</th><th>Thành tiền</th></tr></thead><tbody>{items.map(i => <tr key={i.id}><td><strong>{i.productName}</strong><small>Mã sản phẩm #{i.productId}</small></td><td>{i.quantity}</td><td>{money(i.unitPrice)}</td><td>{money(i.lineTotal)}</td></tr>)}</tbody></table></div>; }
