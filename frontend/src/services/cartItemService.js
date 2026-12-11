import { crud, orderApi } from './api.js';
export const cartItemService = crud(orderApi, '/cart-items');
