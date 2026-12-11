import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { resources, referenceServices } from './resources.js';
import ResourceForm from '../../components/ResourceForm.jsx';
import { dateTime, Empty, ErrorBox, Icon, Loading, money, OrderLines, Status } from '../../components/ui.jsx';
import { errorMessage } from '../../services/api.js';
const get = (row, key) => key.split('.').reduce((a, k) => a?.[k], row);
function display(row, key) {
  const v = get(row, key);
  if (key === 'status') return <Status value={v} />;
  if (['price', 'unitPrice', 'totalAmount', 'lineTotal'].includes(key)) return money(v);
  if (key === 'createdAt') return dateTime(v);
  if (typeof v === 'boolean') return v ? 'Có' : 'Không';
  return v ?? '—';
}
export default function ResourcePage() { const { resource } = useParams(); return resources[resource] ? <ResourceContent key={resource} config={resources[resource]} /> : <Empty title="Không tìm thấy chức năng" />; }
function ResourceContent({ config }) {
  const [rows, setRows] = useState([]), [loading, setLoading] = useState(true), [error, setError] = useState(''), [references, setReferences] = useState({}), [editing, setEditing] = useState(null), [detail, setDetail] = useState(null), [search, setSearch] = useState(''), [notice, setNotice] = useState('');
  async function load() { setLoading(true); setError(''); try { setRows(await config.service.getAll()); } catch (e) { setError(errorMessage(e)); } finally { setLoading(false); } }
  useEffect(() => { load(); }, []);
  async function edit(row) {
    setError('');
    try {
      const refs = [...new Set(config.fields.flatMap(f => f.ref ? [f.ref] : f.type === 'items' ? ['products'] : []))];
      const result = await Promise.all(refs.map(async key => [key, await referenceServices[key].getAll()]));
      setReferences(Object.fromEntries(result)); setEditing({ row: row ? await config.service.getById(row.id) : null });
    } catch (e) { setError(errorMessage(e)); }
  }
  async function remove(row) {
    if (!window.confirm(`Xóa bản ghi #${row.id}? Các chi tiết thuộc bản ghi cũng sẽ bị xóa.`)) return;
    try { await config.service.remove(row.id); setNotice(`Đã xóa #${row.id}`); await load(); } catch (e) { setError(errorMessage(e)); }
  }
  async function view(row) { try { setDetail(await config.service.getById(row.id)); } catch (e) { setError(errorMessage(e)); } }
  const filtered = rows.filter(row => config.columns.some(([key]) => String(get(row, key) || '').toLowerCase().includes(search.toLowerCase())) || String(row.id).includes(search));
  return <><div className="resource-heading"><div className="page-heading"><span className="eyebrow">QUẢN LÝ CỬA HÀNG</span><h1>{config.title} <span className="count-pill">{rows.length}</span></h1><p>Xem, thêm và cập nhật dữ liệu cửa hàng.</p></div><button className="button" onClick={() => edit(null)}><Icon name="plus" size={18} />Thêm mới</button></div>{error && <ErrorBox message={error} retry={load} />}{notice && <p className="success-note" role="status">{notice}</p>}<section className="panel"><div className="panel-heading"><div className="search-form"><Icon name="search" /><input aria-label="Tìm trong danh sách" placeholder="Tìm trong danh sách…" value={search} onChange={e => setSearch(e.target.value)} /></div><button className="text-button" onClick={load}>Làm mới ↻</button></div>{loading ? <Loading /> : !filtered.length ? <Empty title="Chưa có dữ liệu">Thêm một bản ghi hoặc thử từ khóa khác.</Empty> : <div className="table-scroll"><table><thead><tr><th>ID</th>{config.columns.map(([key, label]) => <th key={key}>{label}</th>)}<th className="align-right">Thao tác</th></tr></thead><tbody>{filtered.map(row => <tr key={row.id}><td><span className="record-id">#{row.id}</span></td>{config.columns.map(([key]) => <td key={key}>{display(row, key)}</td>)}<td><div className="table-actions"><button onClick={() => view(row)}>Xem</button><button onClick={() => edit(row)}>Sửa</button><button className="danger-text" onClick={() => remove(row)}>Xóa</button></div></td></tr>)}</tbody></table></div>}</section>{editing && <ResourceForm config={config} row={editing.row} references={references} onClose={() => setEditing(null)} onSaved={() => { setEditing(null); setNotice('Đã lưu dữ liệu thành công'); load(); }} />}{detail && <Detail config={config} row={detail} onClose={() => setDetail(null)} />}</>;
}
function Detail({ config, row, onClose }) {
  useEffect(() => { const el = document.getElementById('detail-dialog'); el.showModal(); return () => { if (el.open) el.close(); }; }, []);
  const columns = [...config.columns, ...config.fields.filter(f => f.type !== 'items' && !config.columns.some(([key]) => key === f.key)).map(f => [f.key, f.label])];
  return <dialog id="detail-dialog" className="detail-dialog" onCancel={onClose}><header><div><span className="eyebrow">CHI TIẾT #{row.id}</span><h2>{config.title}</h2></div><button className="icon-button" aria-label="Đóng chi tiết" onClick={onClose}><Icon name="close" /></button></header><dl className="detail-list">{columns.map(([key, label]) => <div key={key}><dt>{label}</dt><dd>{display(row, key)}</dd></div>)}</dl>{row.items && <OrderLines items={row.items} />}{row.images?.length > 0 && <div className="detail-images">{row.images.map(i => <p key={i.id}>#{i.id} · {i.imageUrl}{i.isPrimary ? ' (đại diện)' : ''}</p>)}</div>}<footer><button className="button" onClick={onClose}>Đóng</button></footer></dialog>;
}
