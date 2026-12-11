import { crud, orderApi } from './api.js';
export const cartService = crud(orderApi, '/carts');
