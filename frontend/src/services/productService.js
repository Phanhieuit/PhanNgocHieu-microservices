import { crud, productApi } from './api.js';
export const productService = crud(productApi, '/products');
