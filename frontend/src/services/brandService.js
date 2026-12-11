import { crud, productApi } from './api.js';
export const brandService = crud(productApi, '/brands');
