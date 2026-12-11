import { crud, orderApi } from './api.js';
export const orderService = crud(orderApi, '/orders');
