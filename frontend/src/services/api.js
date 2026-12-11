import axios from 'axios';
export const productApi = axios.create({ baseURL: import.meta.env.VITE_PRODUCT_API_URL || 'http://localhost:8081/api', timeout: 10000 });
export const orderApi = axios.create({ baseURL: import.meta.env.VITE_ORDER_API_URL || 'http://localhost:8082/api', timeout: 20000 });
export function errorMessage(error) {
  return error.response?.data?.message || (error.code === 'ECONNABORTED' ? 'Yêu cầu mất quá nhiều thời gian. Vui lòng thử lại.' : 'Không thể kết nối máy chủ. Vui lòng kiểm tra kết nối và thử lại.');
}
export function crud(api, path) {
  return {
    getAll: (params = {}, signal) => api.get(path, { params, signal }).then(r => r.data),
    getById: id => api.get(`${path}/${id}`).then(r => r.data),
    create: data => api.post(path, data).then(r => r.data),
    update: (id, data) => api.put(`${path}/${id}`, data).then(r => r.data),
    remove: id => api.delete(`${path}/${id}`).then(r => r.data),
  };
}
