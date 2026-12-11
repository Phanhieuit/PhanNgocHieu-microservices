# Kết quả và cách kiểm thử Lab 02

Đây là kết quả lịch sử Lab 02. Kết quả hiện tại và kiểm thử liên service nằm ở [LAB03.md](LAB03.md); dùng collection Lab03 cho hợp đồng DTO mới.

Đã chạy `mvnw.cmd verify` với JDK 26, đích Java 21, Spring Boot 4.1.1: **BUILD SUCCESS**, Product Service 3 test và Order Service 4 test, không lỗi, không bỏ qua. Kết quả bao gồm hai context-load test và năm luồng kiểm thử API gồm nhiều yêu cầu HTTP.

Các test API dùng Spring Boot + MockMvc + repository JPA thật với H2 trong bộ nhớ. Ngoài ra, hai JAR đã được khởi động tạm ở localhost 18081/18082 với H2 bên ngoài JAR, chạy tuần tự **52 request HTTP và 53 assertion** theo đúng collection và đạt toàn bộ. Hai server tạm đã được dừng sau kiểm tra. Đây là kiểm thử tích hợp controller/service/database tạm; không phải xác nhận kết nối MySQL/SQL Server trên máy người chạy. Driver MySQL và SQL Server được đóng gói cho ứng dụng thật, H2 chỉ có scope test.

| Nội dung | Kết quả tự động |
|---|---|
| Tạo, danh sách, xem theo ID, sửa, xóa 8 resource | Đạt |
| Lọc sản phẩm kết hợp tên, danh mục, thương hiệu | Đạt |
| Lọc ảnh, giỏ, chi tiết giỏ, đơn và chi tiết đơn | Đạt |
| Chặn tên trống, giá âm, số lượng không hợp lệ | Đạt |
| Validate chi tiết lồng trong đơn và ảnh lồng trong sản phẩm | Đạt |
| Trạng thái đơn không hợp lệ | Đạt |
| Sai kiểu ID, JSON lỗi, ID hoặc quan hệ không tồn tại | Đạt |
| Danh mục trùng tên không phân biệt hoa/thường | Đạt |
| Chặn xóa danh mục/thương hiệu đang có sản phẩm | Đạt |
| Cascade xóa ảnh/chi tiết cùng bản ghi cha | Đạt |
| Tổng tiền thập phân khi tạo/sửa/xóa chi tiết hoặc sửa đơn | Đạt |

Trước khi nộp, chạy hai service bằng database thật theo README, chạy Postman Collection Runner và chụp các bằng chứng: log khởi động hai cổng; 4 bảng ở mỗi database; POST 201, GET/PUT/DELETE 200, yêu cầu sai 400 và không tìm thấy 404. Chạy lại GET sau thao tác cập nhật/xóa để đối chiếu dữ liệu đã lưu.

Chưa chạy Postman UI trên database thật trong phiên này vì MySQL chưa hoạt động và SQL Server chưa có TCP listener ở cổng cấu hình mặc định. Collection đã được cung cấp để chạy sau khi cấu hình hai database. Không dùng ảnh hoặc kết quả kiểm thử giả trong báo cáo.
