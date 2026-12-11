import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { productService } from '../../services/productService.js';
import { categoryService } from '../../services/categoryService.js';
import { brandService } from '../../services/brandService.js';
import { errorMessage } from '../../services/api.js';
import { Empty, ErrorBox, Icon, Loading, money, ProductArt, ProductVisual } from '../../components/ui.jsx';
import { useCart } from '../../store/CartContext.jsx';
export default function Catalog({ home = false }) {
  const [params, setParams] = useSearchParams();
  const [rows, setRows] = useState([]), [categories, setCategories] = useState([]), [brands, setBrands] = useState([]);
  const [loading, setLoading] = useState(true), [error, setError] = useState(''), [reload, setReload] = useState(0);
  const [keyword, setKeyword] = useState(params.get('name') || '');
  const { add } = useCart();
  useEffect(() => {
    const controller = new AbortController(); setLoading(true); setError('');
    productService.getAll(Object.fromEntries(params), controller.signal).then(setRows).catch(e => { if (e.code !== 'ERR_CANCELED') setError(errorMessage(e)); }).finally(() => { if (!controller.signal.aborted) setLoading(false); });
    return () => controller.abort();
  }, [params, reload]);
  useEffect(() => { Promise.all([categoryService.getAll(), brandService.getAll()]).then(([c, b]) => { setCategories(c); setBrands(b); }).catch(() => {}); }, [reload]);
  function filter(key, value) { const next = new URLSearchParams(params); if (value) next.set(key, value); else next.delete(key); setParams(next); }
  return <>{home && <section className="hero"><div className="hero-copy"><span className="eyebrow">CHO MỖI NGÀY LÀM VIỆC</span><h1>Góc làm việc nhỏ.<br /><em>Cảm hứng lớn.</em></h1><p>Phụ kiện được chọn lọc để bạn làm việc thoải mái hơn, tập trung hơn và theo cách của riêng mình.</p><a className="button" href="#catalog">Khám phá bộ sưu tập <Icon /></a><div className="hero-note"><span>01 — 10</span><span>Thiết bị thiết yếu, thiết kế tinh gọn</span></div></div><div className="hero-art"><div className="hero-circle" /><ProductArt name="Keyboard" /><span className="art-label">THE EVERYDAY COLLECTION <span>↗</span></span><div className="floating-tag"><i />Không gian gọn. Ý tưởng mở.</div></div></section>}
    <section className="catalog-section" id="catalog"><div className="section-heading"><div><span className="eyebrow">CHỌN ĐIỀU PHÙ HỢP VỚI BẠN</span><h1>{home ? 'Thiết yếu cho bàn làm việc' : 'Tất cả sản phẩm'}<span className="count-pill">{rows.length}</span></h1></div><p>Từ những chi tiết nhỏ nhất.</p></div>
      <div className="catalog-toolbar"><div className="category-tabs"><button className={!params.get('categoryId') ? 'selected' : ''} onClick={() => filter('categoryId', '')}>Tất cả</button>{categories.map(c => <button key={c.id} className={params.get('categoryId') === String(c.id) ? 'selected' : ''} onClick={() => filter('categoryId', String(c.id))}>{c.name}</button>)}</div><form className="search-form" onSubmit={e => { e.preventDefault(); filter('name', keyword.trim()); }}><input aria-label="Tìm sản phẩm" value={keyword} onChange={e => setKeyword(e.target.value)} placeholder="Tìm sản phẩm…" /><button aria-label="Tìm kiếm"><Icon name="search" /></button></form></div>
      <div className="catalog-meta"><span>{loading ? 'Đang tìm sản phẩm…' : `${rows.length} sản phẩm được tìm thấy`}</span><label>Thương hiệu <select value={params.get('brandId') || ''} onChange={e => filter('brandId', e.target.value)}><option value="">Tất cả thương hiệu</option>{brands.map(b => <option value={b.id} key={b.id}>{b.name}</option>)}</select></label></div>
      {loading ? <Loading /> : error ? <ErrorBox message={error} retry={() => setReload(x => x + 1)} /> : rows.length === 0 ? <Empty title="Chưa tìm thấy sản phẩm">Thử từ khóa hoặc danh mục khác nhé.</Empty> : <div className="product-grid">{rows.map((p, i) => <article className="product-card" key={p.id}><Link to={`/products/${p.id}`} className={`product-picture tone-${i % 4}`}><ProductVisual product={p} /><span className="product-marker">{String(i + 1).padStart(2, '0')}</span></Link><div className="product-card-meta"><small>{p.brand?.name || 'Desk Supply'}</small><small>{p.category?.name || 'Phụ kiện'}</small></div><Link className="product-name" to={`/products/${p.id}`}>{p.name}</Link><div className="product-bottom"><strong>{money(p.price)}</strong><button className="add-button" aria-label={`Thêm ${p.name} vào giỏ`} title="Thêm vào giỏ" onClick={() => add(p.id)}><Icon name="plus" size={18} /></button></div></article>)}</div>}
    </section><section className="store-note"><Icon name="check" size={24} /><div><h3>Chọn đơn giản, làm việc thoải mái.</h3><p>Xem kỹ thông tin sản phẩm và giá hiện tại trước khi đặt hàng.</p></div><Link to="/cart">Đến giỏ hàng <Icon /></Link></section></>;
}
