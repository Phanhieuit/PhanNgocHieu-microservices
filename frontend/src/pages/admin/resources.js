import { categoryService } from '../../services/categoryService.js';
import { brandService } from '../../services/brandService.js';
import { productService } from '../../services/productService.js';
import { productImageService } from '../../services/productImageService.js';
import { cartService } from '../../services/cartService.js';
import { cartItemService } from '../../services/cartItemService.js';
import { orderService } from '../../services/orderService.js';
import { orderItemService } from '../../services/orderItemService.js';
const f = (key, label, type = 'text', opts = {}) => ({ key, label, type, ...opts });
const name = f('name', 'Tên', 'text', { required: true, maxLength: 100 });
const description = f('description', 'Mô tả', 'textarea', { maxLength: 500 });
const qty = f('quantity', 'Số lượng', 'number', { min: 1, max: 10000, required: true });
const product = f('productId', 'Sản phẩm', 'select', { ref: 'products', required: true });
const lines = f('items', 'Sản phẩm', 'items');
const detailFields = parent => [f(`${parent}Id`, parent === 'cart' ? 'Giỏ hàng' : 'Đơn hàng', 'select', { ref: parent === 'cart' ? 'carts' : 'orders', required: true, immutable: true }), product, qty];
export const resources = {
  categories: { title: 'Danh mục', service: categoryService, columns: [['name', 'Danh mục'], ['description', 'Mô tả']], fields: [name, description] },
  brands: { title: 'Thương hiệu', service: brandService, columns: [['name', 'Thương hiệu'], ['description', 'Mô tả']], fields: [name, description] },
  products: { title: 'Sản phẩm', service: productService, columns: [['name', 'Sản phẩm'], ['category.name', 'Danh mục'], ['price', 'Giá bán'], ['quantity', 'Số lượng']], fields: [{ ...name, maxLength: 150 }, f('price', 'Giá bán (VNĐ)', 'number', { min: .01, step: .01, required: true }), { ...qty, min: 0 }, f('categoryId', 'Danh mục', 'select', { ref: 'categories' }), f('brandId', 'Thương hiệu', 'select', { ref: 'brands' }), { ...description, maxLength: 1000 }] },
  'product-images': { title: 'Hình ảnh sản phẩm', service: productImageService, columns: [['productId', 'Mã sản phẩm'], ['imageUrl', 'Đường dẫn'], ['isPrimary', 'Ảnh đại diện']], fields: [{ ...product, immutable: true }, f('imageUrl', 'Đường dẫn hình ảnh', 'text', { required: true, maxLength: 500 }), f('isPrimary', 'Ảnh đại diện', 'checkbox')] },
  orders: { title: 'Đơn hàng', service: orderService, columns: [['customerName', 'Khách hàng'], ['createdAt', 'Ngày đặt'], ['status', 'Trạng thái'], ['inventoryStatus', 'Kết quả giữ kho'], ['totalAmount', 'Tổng tiền']], fields: [f('customerName', 'Tên khách hàng', 'text', { required: true, maxLength: 150 }), f('customerPhone', 'Điện thoại', 'tel', { maxLength: 20 }), f('shippingAddress', 'Địa chỉ giao hàng', 'textarea', { maxLength: 300 }), f('status', 'Trạng thái', 'status', { editOnly: true }), { ...lines, required: true, createOnly: true }] },
  'order-items': { title: 'Chi tiết đơn hàng', service: orderItemService, columns: [['orderId', 'Mã đơn'], ['productName', 'Sản phẩm'], ['quantity', 'Số lượng'], ['lineTotal', 'Thành tiền']], fields: detailFields('order') },
  carts: { title: 'Giỏ hàng', service: cartService, columns: [['customerName', 'Khách hàng'], ['customerId', 'Mã khách'], ['createdAt', 'Ngày tạo'], ['totalAmount', 'Tổng tiền']], fields: [f('customerId', 'Mã khách hàng', 'number', { min: 1 }), f('customerName', 'Tên khách hàng', 'text', { maxLength: 150 }), lines] },
  'cart-items': { title: 'Chi tiết giỏ hàng', service: cartItemService, columns: [['cartId', 'Mã giỏ'], ['productName', 'Sản phẩm'], ['quantity', 'Số lượng'], ['lineTotal', 'Thành tiền']], fields: detailFields('cart') },
};
export const referenceServices = { categories: categoryService, brands: brandService, products: productService, carts: cartService, orders: orderService };
