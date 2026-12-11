# Thiết kế database

Lab 03 tiếp tục dùng schema này. API hiện dùng DTO; tên và giá sản phẩm ở mọi đường ghi dữ liệu đơn/giỏ được lấy qua ProductClient. Giá sản phẩm tạo/sửa qua API phải lớn hơn 0. Các ghi chú phạm vi Lab 02 dưới đây được giữ để đối chiếu lịch sử.

Hai service sở hữu dữ liệu riêng. Không tạo khóa ngoại, JOIN hoặc entity JPA xuyên database. Mã sản phẩm trong Order Service chỉ là tham chiếu nghiệp vụ và bản chụp tên/giá ở thời điểm nhập đơn.

```mermaid
erDiagram
    categories ||--o{ products : category_id
    brands ||--o{ products : brand_id
    products ||--o{ product_images : product_id
    orders ||--o{ order_items : order_id
    carts ||--o{ cart_items : cart_id
```

`categories`, `brands`, `products`, `product_images` thuộc MySQL `lab02_product_db`. Bốn bảng còn lại thuộc SQL Server `lab02_order_db`. `id` của mọi bảng là khóa chính BIGINT tự tăng.

| Bảng | Cột chính và ràng buộc |
|---|---|
| categories | name VARCHAR(100) bắt buộc, duy nhất; description VARCHAR(500) |
| brands | name VARCHAR(100) bắt buộc, duy nhất; description VARCHAR(500) |
| products | name VARCHAR(150) bắt buộc; price DECIMAL(15,2) >= 0; quantity INTEGER >= 0, mặc định 0; description VARCHAR(1000); category_id, brand_id là FK tùy chọn |
| product_images | product_id FK bắt buộc; image_url VARCHAR(500) bắt buộc; is_primary BOOLEAN/BIT mặc định false |
| carts | customer_id BIGINT tham chiếu nghiệp vụ; customer_name VARCHAR(150); created_at tự sinh |
| cart_items | cart_id FK bắt buộc; product_id BIGINT > 0; product_name VARCHAR(150); quantity INTEGER >= 1; unit_price DECIMAL(15,2) >= 0 nếu có |
| orders | customer_name VARCHAR(150) bắt buộc; customer_phone VARCHAR(20); shipping_address VARCHAR(300); status VARCHAR(30); total_amount DECIMAL(15,2); created_at tự sinh |
| order_items | order_id FK bắt buộc; product_id BIGINT > 0; product_name VARCHAR(150); quantity INTEGER >= 1; unit_price DECIMAL(15,2) bắt buộc, >= 0 |

SQL Server sử dụng chuỗi Unicode do JDBC gửi dưới dạng Unicode; dữ liệu tiếng Việt đi qua API JSON UTF-8. Kiểu timestamp, boolean và identity vật lý do dialect Hibernate của từng hệ CSDL sinh ra.

Xóa sản phẩm xóa ảnh; xóa giỏ hoặc đơn xóa chi tiết bằng cascade/orphanRemoval. Danh mục và thương hiệu có sản phẩm sẽ bị chặn xóa ở Service. Tổng tiền được tính lại khi tạo/sửa/xóa chi tiết đơn hoặc thay danh sách chi tiết. Lab 02 chưa kiểm tra tồn kho, giá thực tế từ Product Service hoặc trạng thái thanh toán.
