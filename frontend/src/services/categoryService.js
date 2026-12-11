import { crud, productApi } from './api.js';
export const categoryService = crud(productApi, '/categories');
