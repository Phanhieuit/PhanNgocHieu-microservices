import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { productService } from '../../services/productService.js';
import { errorMessage } from '../../services/api.js';
import { ErrorBox, Icon, Loading, money, ProductVisual } from '../../components/ui.jsx';
import { useCart } from '../../store/CartContext.jsx';
export default function ProductDetail() {
  const { id } = useParams(), { add } = useCart();
  const [product, setProduct] = useState(null), [error, setError] = useState(''), [quantity, setQuantity] = useState(1);
  useEffect(() => { let active = true; setProduct(null); setError(''); productService.getById(id).then(p => { if (active) setProduct(p); }).catch(e => { if (active) setError(errorMessage(e)); }); return () => { active = false; }; }, [id]);
  if (error) return <ErrorBox message={error} />;
  if (!product) return <Loading />;
  return <><div className="breadcrumb"><Link to="/products">Sản phẩm</Link><span>/</span>{product.name}</div><section className="product-detail"><div className="detail-visual"><ProductVisual product={product} /></div><div className="detail-copy"><span className="eyebrow">{product.brand?.name || 'DESK SUPPLY'} · {product.category?.name || 'PHỤ KIỆN'}</span><h1>{product.name}</h1><p className="detail-price">{money(product.price)}</p><p>{product.description || 'Một lựa chọn cho góc làm việc của bạn.'}</p><div className="detail-meta"><span>Mã sản phẩm</span><strong>#{product.id}</strong><span>Số lượng trong kho</span><strong>{product.quantity}</strong></div><label className="quantity-label">Số lượng <input type="number" min="1" max="10000" value={quantity} onChange={e => setQuantity(e.target.value)} /></label><button className="button wide" disabled={!Number.isInteger(Number(quantity)) || Number(quantity) < 1 || Number(quantity) > 10000} onClick={() => add(product.id, Number(quantity))}>Thêm vào giỏ hàng <Icon name="cart" /></button><Link className="text-button" to="/cart">Xem giỏ hàng →</Link></div></section></>;
}
