# Đối chiếu Lab 03 và kết quả kiểm thử

Nguồn yêu cầu: LTW3_Lab_03.pdf, 22 trang. Tiếp tục hai service và đề tài Lab 02, không thay database. Không làm tài liệu Word theo yêu cầu của người dùng.

| Phần | Yêu cầu | Triển khai |
|---|---|---|
| A, trang 2-6 | Request/Response DTO, Validation, Exception Handling, dữ liệu mẫu | Records trong `dto/` của cả hai service, mapper tường minh, lỗi `ApiError`, 5 danh mục/5 thương hiệu/10 sản phẩm/10 ảnh khi DB trống |
| B, trang 7-11 | RestClient, địa chỉ service cấu hình ngoài mã, API kiểm tra và lỗi | `ProductClient`, `services.product.url`, timeout 2s/5s, `GET /api/orders/product/{id}`, HTTP 404/502/503 |
| C, trang 11-14 | Đặt hàng qua ít nhất hai service, lấy giá/tên, tính tiền, lưu đơn và chi tiết | POST `/api/orders` nhận mã/số lượng; gọi Product, lưu bản chụp tên/giá; transaction và rollback khi bất kỳ dòng nào lỗi |
| D, trang 14-21 | React, Axios, cấu trúc thư mục, CORS tập trung, giao diện Client | Vite React, Router, API modules dùng `.env`, ClientLayout, danh sách/chi tiết, tìm/lọc, giỏ, checkout, kết quả đơn |
| E, trang 22 | DTO các CRUD còn lại, AdminLayout, biểu mẫu CRUD, hiển thị lỗi | Cả 8 resource dùng DTO và có trang quản trị; dropdown quan hệ, trình nhập dòng sản phẩm, chi tiết, lỗi backend, dashboard |
| Quản lý mã nguồn | Commit và cập nhật GitHub | Thay đổi ở repository hiện tại; commit cục bộ sau kiểm tra, lệnh push trong README |

## Hợp đồng đáng chú ý

- Product Request: name, price > 0, quantity >= 0, description, categoryId, brandId, images (tùy chọn). Product Response gồm DTO danh mục/thương hiệu/ảnh, không có quan hệ ngược.
- Order Request: customerName, customerPhone, shippingAddress, items bắt buộc ít nhất 1 dòng. Mỗi dòng chỉ có productId > 0 và quantity 1-10000, tối đa 100 dòng.
- Order Update: thông tin khách, status hợp lệ; items tùy chọn. Khi có items, giá được lấy lại từ Product; khi bỏ items, giữ snapshot hiện có.
- Cart/CartItem/OrderItem cũng lấy tên và giá qua ProductClient ở các đường create/update, tránh lách quy tắc giá qua CRUD riêng.
- Tổng tiền dùng BigDecimal, trả thêm lineTotal cho từng dòng. createdAt, totalAmount, ID và tên/giá snapshot do server quyết định.
- Error Response thống nhất `{timestamp,status,message,path,errors}`. Validation chỉ rõ trường; không trả stack trace hoặc body lỗi nội bộ của service phụ thuộc.
- CORS chỉ cho các origin cấu hình; xóa toàn bộ `@CrossOrigin("*")` ở controller.

## Kiểm thử đã thực hiện

- `mvnw.cmd verify`: **14 test đạt** (Product 5, Order 9), không lỗi hoặc bỏ qua. Bao gồm các luồng CRUD 8 resource, dữ liệu sai, trường lồng, sai ID/quan hệ, CORS cho phép/từ chối origin, snapshot giá, tính tổng và cascade.
- HTTP dependency giả: 404, 500, JSON lỗi, 204 rỗng, giá âm, không kết nối và read timeout. Xác nhận mã 404/502/503 đúng.
- Transaction: nếu sản phẩm thứ hai không tồn tại, không tạo đơn dở; nếu sửa đơn thất bại, thông tin khách, dòng hàng và tổng tiền cũ được giữ.
- Hai JAR chạy qua HTTP với H2 riêng: **59 request, 64 assertion đạt** theo collection Lab 03. RestClient thật nối hai ứng dụng đang chạy, không mock ở bước này.
- Dừng Product Service thật trong môi trường thử: endpoint tra cứu và POST đặt hàng đều trả 503; số đơn không tăng, không lưu đơn dở.
- React `npm run build` thành công. Kiểm tra trình duyệt: tải 10 sản phẩm; thêm chuột và bàn phím; đổi số lượng; đặt đơn 1.550.000₫; giỏ được xóa; Admin nhìn thấy và đổi trạng thái thành Đã xác nhận; lỗi trùng tên thương hiệu hiển thị đúng; tạo thương hiệu mới thành công.
- Kiểm tra bố cục desktop 1280px và mobile 390px; sản phẩm chuyển 4/2 cột, không tràn ngang toàn trang. Bảng quản trị được bọc trong vùng cuộn ngang.

Các kiểm thử tích hợp dùng H2 tạm riêng để không sửa dữ liệu MySQL/SQL Server của người dùng. Chúng không thay thế việc xác nhận driver/quyền/port của database thật. MySQL 3306 đã lắng nghe khi kiểm tra; SQL Server 1433 chưa lắng nghe. Cần hoàn tất cấu hình SQL login và TCP/IP theo README để chạy đủ hai service với DB thật.

## Giới hạn theo phạm vi lab

Chưa triển khai xác thực/phân quyền theo ghi chú trang 22. Chưa thanh toán, giữ hoặc trừ tồn kho, chưa có distributed transaction/idempotency xuyên service. Product chỉ được đọc trong nghiệp vụ đặt hàng; transaction bảo vệ dữ liệu trong Order database. Giỏ và danh sách mã đơn của Client lưu ở trình duyệt; Admin vẫn CRUD được giỏ server. Không tự đăng mã nguồn lên GitHub bằng chỉ dẫn trong PDF.
