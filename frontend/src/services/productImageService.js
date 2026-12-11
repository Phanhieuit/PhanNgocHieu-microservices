import { crud, productApi } from './api.js';
export const productImageService = crud(productApi, '/product-images');
