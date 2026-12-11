import { crud, orderApi } from './api.js';
export const orderItemService = crud(orderApi, '/order-items');
