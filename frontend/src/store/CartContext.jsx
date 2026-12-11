import { createContext, useContext, useEffect, useState } from 'react';
const Context = createContext(null);
const KEY = 'desk-supply-cart';
function readCart() {
  try {
    const data = JSON.parse(localStorage.getItem(KEY) || '[]');
    if (!Array.isArray(data)) return [];
    return data.filter(i => Number.isSafeInteger(i.productId) && i.productId > 0 && Number.isInteger(i.quantity) && i.quantity > 0 && i.quantity <= 10000);
  } catch { return []; }
}
export function CartProvider({ children }) {
  const [items, setItems] = useState(readCart);
  const [notice, setNotice] = useState('');
  useEffect(() => { try { localStorage.setItem(KEY, JSON.stringify(items)); } catch { /* Cart remains usable without persistent storage. */ } }, [items]);
  useEffect(() => { if (!notice) return; const t = setTimeout(() => setNotice(''), 3000); return () => clearTimeout(t); }, [notice]);
  function add(productId, quantity = 1) {
    setItems(old => {
      const existing = old.find(i => i.productId === productId);
      return existing ? old.map(i => i.productId === productId ? { ...i, quantity: Math.min(10000, i.quantity + quantity) } : i) : [...old, { productId, quantity }];
    });
    setNotice('Đã thêm sản phẩm vào giỏ hàng');
  }
  function update(productId, quantity) {
    if (!Number.isInteger(quantity) || quantity < 1 || quantity > 10000) return;
    setItems(old => old.map(i => i.productId === productId ? { ...i, quantity } : i));
  }
  return <Context.Provider value={{ items, add, update, remove: id => setItems(old => old.filter(i => i.productId !== id)), clear: () => setItems([]), count: items.reduce((n, i) => n + i.quantity, 0) }}>
    {children}{notice && <div className="toast" role="status">✓ {notice}</div>}
  </Context.Provider>;
}
export function useCart() { return useContext(Context); }
