# Phân tích đề tài Lab 02

Cập nhật Lab 03: Product và Order đã giao tiếp qua RestClient để lấy tên/giá và tạo đơn hàng, kèm React Client/Admin. Các quy trình Inventory/Payment/Customer bên dưới vẫn là kế hoạch; xem [LAB03.md](LAB03.md) để đối chiếu phần đã thực hiện.

Đề tài: **Quản lý bán hàng phụ kiện máy tính**. Lab 02 triển khai database và RESTful API CRUD cho Product Service và Order Service. Các service và quy trình phối hợp còn lại là thiết kế cho những lab sau.

## A. Chức năng hệ thống

Admin và Client là hai nhóm giao diện, không phải hai microservice.

| Nhóm Admin | Chức năng dự kiến |
|---|---|
| Quản lý sản phẩm | Danh mục, thương hiệu, sản phẩm, hình ảnh, giá bán |
| Quản lý đơn hàng | Xem chi tiết, xác nhận, giao hàng, hoàn tất, hủy đơn |
| Quản lý khách hàng | Hồ sơ, địa chỉ nhận hàng, lịch sử mua hàng |
| Quản lý kho | Nhập, xuất, tồn, giữ hàng, hoàn lại hàng |
| Quản lý thanh toán | Giao dịch, xác nhận thanh toán, hoàn tiền |
| Quản lý nhân viên | Tài khoản, phân quyền, khóa tài khoản |

| Nhóm Client | Chức năng dự kiến |
|---|---|
| Tra cứu sản phẩm | Danh sách, tìm theo tên, lọc danh mục/thương hiệu, xem chi tiết |
| Giỏ hàng | Thêm sản phẩm, sửa số lượng, xóa khỏi giỏ |
| Đặt hàng | Nhập thông tin nhận hàng, kiểm tra tổng tiền, xác nhận đơn |
| Tài khoản | Đăng ký, đăng nhập, sửa hồ sơ/địa chỉ |
| Thanh toán | Chọn phương thức, theo dõi kết quả |
| Theo dõi đơn | Lịch sử, trạng thái, yêu cầu hủy đơn |

## B. Quy trình nghiệp vụ

| Quy trình | Đối tượng | Service liên quan |
|---|---|---|
| Quản lý, tra cứu sản phẩm | Admin/Client | Product |
| Thêm sản phẩm vào giỏ | Client | Order, Product |
| Đặt hàng, giữ tồn kho | Client | Customer, Order, Product, Inventory |
| Thanh toán đơn hàng | Client | Order, Payment |
| Hủy đơn, hoàn hàng/tiền | Admin/Client | Order, Inventory, Payment |
| Nhập kho, điều chỉnh tồn | Admin | Inventory, Product |
| Quản lý nhân viên | Admin | Employee |

Quy trình đặt hàng có giao tiếp giữa service:

1. Order nhận yêu cầu đặt hàng từ khách hàng.
2. Order lấy tên/giá hiện hành từ Product và địa chỉ từ Customer.
3. Order yêu cầu Inventory kiểm tra và giữ hàng.
4. Khi thành công, Order lưu đơn cùng bản chụp tên/giá, tự tính tổng tiền.
5. Nếu thiếu hàng, trả lỗi. Nếu lưu đơn thất bại sau khi giữ hàng, giải phóng phần hàng đã giữ.

Quy trình thanh toán có giao tiếp giữa service:

1. Order cung cấp mã đơn và số tiền cho Payment.
2. Payment tạo giao dịch, trả thông tin thanh toán cho khách.
3. Payment xác minh kết quả và thông báo cho Order.
4. Order cập nhật kết quả, dùng mã giao dịch duy nhất để tránh xử lý lặp. Khi hết hạn/thất bại, phối hợp Inventory giải phóng giữ hàng theo chính sách.

## C. Business Microservices dự kiến

| Service | Chức năng phụ trách | Service cần giao tiếp |
|---|---|---|
| Product | Danh mục, thương hiệu, sản phẩm, ảnh, giá niêm yết | Order, Inventory |
| Order | Giỏ, đơn, chi tiết, tổng tiền, trạng thái đơn | Product, Customer, Inventory, Payment |
| Customer | Hồ sơ, địa chỉ khách hàng | Order |
| Inventory | Nhập/xuất/tồn, giữ hàng, hoàn hàng | Product, Order |
| Payment | Phương thức, giao dịch, kết quả và hoàn tiền | Order |
| Employee | Hồ sơ, tài khoản, quyền nhân viên | Dịch vụ xác thực khi phát triển thêm |

Hai service thực hiện trong Lab 02:

- Product: MySQL `lab02_product_db`, cổng 8081, bốn bảng categories/brands/products/product_images.
- Order: SQL Server `lab02_order_db`, cổng 8082, bốn bảng carts/cart_items/orders/order_items.

Mỗi service có Entity, Repository, Service, Controller và cấu hình riêng. Không có JPA hoặc truy vấn xuyên database. Lab 02 chưa thực hiện gọi giữa service, giữ tồn kho, xác thực hay thanh toán. Thiết kế chi tiết ở [DATABASE.md](DATABASE.md), kết quả kiểm thử ở [KIEM_THU.md](KIEM_THU.md).
