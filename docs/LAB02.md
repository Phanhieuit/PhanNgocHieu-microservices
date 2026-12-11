> Tài liệu lịch sử Lab 02. API và frontend hiện tại đã được cập nhật trong Lab 03; xem README ở thư mục gốc để chạy phiên bản hiện tại.

# Lab 02 - Quản lý bán hàng phụ kiện máy tính

Hai ứng dụng Spring Boot độc lập, xây dựng database và REST API CRUD theo Lab 02. Giao tiếp giữa các service thuộc phạm vi Lab 03.

| Service | Cổng | Database | Bảng |
|---|---:|---|---|
| Product Service | 8081 | MySQL `lab02_product_db` | categories, brands, products, product_images |
| Order Service | 8082 | SQL Server `lab02_order_db` | orders, order_items, carts, cart_items |

Mã nguồn: `backend/<service>/src/main/java/com/example/.../{entity,repository,service,controller}`. Mỗi service sở hữu database riêng; `productId` trong Order Service chỉ là mã tham chiếu, không có khóa ngoại hoặc truy vấn trực tiếp sang MySQL.

## 1. Chuẩn bị

- JDK **21 trở lên**. Kiểm tra `java -version` và `javac -version`. Bản này đã build bằng JDK 26, biên dịch đích Java 21.
- Internet ở lần build đầu để Maven Wrapper tự tải Maven và dependency. Không cần cài `mvn` riêng.
- MySQL/XAMPP và Microsoft SQL Server + SSMS. Có thể dùng SQL Server Express.
- Postman để kiểm thử; Node.js chỉ cần nếu muốn mở giao diện HTML đi kèm.

Mở PowerShell tại thư mục project:

```powershell
cd D:\lab02-microservices-main
powershell -ExecutionPolicy Bypass -File .\scripts\Setup.ps1
```

Script chỉ tạo `.env` từ `.env.example` nếu chưa có, giữ nguyên file đã tồn tại. `.env` được Spring Boot đọc khi chạy từ thư mục của từng service, không cần thêm thư viện dotenv. Không đưa mật khẩu thật vào Git.

## 2. MySQL cho Product Service

1. Mở XAMPP Control Panel, nhấn **Start** ở MySQL; kiểm tra port (thường 3306).
2. Có thể chạy `database/create-mysql.sql` bằng phpMyAdmin/Workbench. URL mặc định cũng cho phép tự tạo database nếu tài khoản có quyền.
3. Sửa `backend/product-service/.env`:

```dotenv
MYSQL_USER=root
MYSQL_PASSWORD=
MYSQL_URL=jdbc:mysql://localhost:3306/lab02_product_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh
SEED_DATA=true
```

XAMPP mặc định thường để mật khẩu root trống. Nếu đã đặt mật khẩu, điền đúng giá trị. `SEED_DATA=true` tạo danh mục, thương hiệu và 10 sản phẩm mẫu khi database đang trống. Đặt `false` nếu muốn tự tạo toàn bộ qua Postman.

## 3. SQL Server cho Order Service

1. Đăng nhập SSMS vào đúng instance, ví dụ `localhost` hoặc `.\SQLEXPRESS`.
2. Mở và thực thi **`database/create-sqlserver.sql`** để tạo `lab02_order_db`. SQL Server cần database này tồn tại trước khi chạy service.
3. Dùng SQL Server Configuration Manager → SQL Server Network Configuration → Protocols for instance đang dùng → bật **TCP/IP**. Trong Properties → IP Addresses → IPAll, đặt một TCP Port cố định (ví dụ 1433) và bỏ TCP Dynamic Ports nếu đang dùng. Khởi động lại đúng service SQL Server sau khi lưu. Nếu máy có nhiều instance, mỗi instance phải dùng một port khác nhau.
4. JDBC cấu hình mặc định dùng **SQL Server Authentication**. Nếu chưa có tài khoản phù hợp, cấu hình Mixed Mode trong Server Properties → Security, tạo/cho phép một SQL login và cấp quyền trên database lab (có thể dùng `db_owner` cho môi trường học tập). Không đổi mật khẩu tài khoản khác nếu không biết cách quản lý tài khoản đó.
5. Sửa `backend/order-service/.env` bằng thông tin thật:

```dotenv
SQLSERVER_USER=sa
SQLSERVER_PASSWORD=mat_khau_SQL_Server_cua_ban
SQLSERVER_URL=jdbc:sqlserver://localhost:1433;databaseName=lab02_order_db;encrypt=true;trustServerCertificate=true
```

Thay `sa` bằng SQL login của bạn nếu cần. Nếu instance dùng port khác, thay `1433`. Với named instance và SQL Server Browser đã bật, có thể dùng `jdbc:sqlserver://localhost;instanceName=SQLEXPRESS;databaseName=lab02_order_db;encrypt=true;trustServerCertificate=true`. Khuyến nghị dùng port cố định để dễ kiểm tra.

Việc SSMS đăng nhập thành công bằng Windows Authentication chưa chứng minh JDBC có thể kết nối TCP bằng SQL login. Khi kiểm tra môi trường hiện tại, SQL Server đã chạy nhưng chưa có listener TCP 1433; MySQL 3306 cũng chưa chạy.

## 4. Build và kiểm thử

Từ thư mục gốc:

```powershell
.\mvnw.cmd clean verify
```

Chờ **BUILD SUCCESS**. Lệnh chạy 7 bài kiểm thử với database H2 tạm thời chỉ trong test, rồi tạo:

- `backend/product-service/target/product-service-0.0.1-SNAPSHOT.jar`
- `backend/order-service/target/order-service-0.0.1-SNAPSHOT.jar`

Test không cần khởi động MySQL/SQL Server và không sửa dữ liệu đang dùng. Khi chạy ứng dụng thật, H2 không được dùng; cần làm xong bước 2 và 3. Kết quả test nằm trong `target/surefire-reports/` của từng service.

## 5. Chạy hai service

Mở **hai cửa sổ PowerShell** tại thư mục gốc, giữ chúng mở trong khi sử dụng.

Cửa sổ 1:

```powershell
cd D:\lab02-microservices-main
powershell -ExecutionPolicy Bypass -File .\scripts\Run-Service.ps1 -Service product
```

Cửa sổ 2:

```powershell
cd D:\lab02-microservices-main
powershell -ExecutionPolicy Bypass -File .\scripts\Run-Service.ps1 -Service order
```

Hoặc chạy bằng Maven trong từng thư mục service:

```powershell
cd D:\lab02-microservices-main\backend\product-service
.\mvnw.cmd spring-boot:run
```

```powershell
cd D:\lab02-microservices-main\backend\order-service
.\mvnw.cmd spring-boot:run
```

Chờ log **Started ProductServiceApplication** và **Started OrderServiceApplication**. Hibernate tự tạo 4 bảng trong mỗi database nhờ `ddl-auto=update` (dành cho môi trường học tập).

Kiểm tra trên trình duyệt hoặc PowerShell:

```powershell
Invoke-RestMethod http://localhost:8081/api/products
Invoke-RestMethod http://localhost:8082/api/orders
```

Kết quả là JSON; Order Service mới chạy có thể trả `[]`. Truy cập `/` của service có thể trả 404 vì các API nằm dưới `/api`. Dừng ứng dụng bằng **Ctrl+C** tại từng cửa sổ. Sau khi sửa Java, chạy lại `clean verify` trước khi dùng script chạy JAR.

## 6. Postman và giao diện

Trong Postman chọn **Import**, mở `postman/Lab02.postman_collection.json`. Các biến `productBase` và `orderBase` đã đặt sẵn cho localhost. Chọn **Run collection**, chạy toàn bộ theo thứ tự. Collection tạo dữ liệu thử có hậu tố thời gian, lưu ID tự động, thử GET/PUT/DELETE, kiểm tra lỗi và dọn các bản ghi do nó tạo. Chỉ chạy trên database lab; nếu dừng giữa chừng, một số bản ghi thử sẽ còn lại.

Nếu muốn thử bằng giao diện, mở cửa sổ thứ ba:

```powershell
cd D:\lab02-microservices-main
node .\scripts\serve-frontend.mjs
```

Mở **http://localhost:5500** → **Quản trị dữ liệu** để CRUD cả 8 bảng, hoặc **Danh sách sản phẩm** để xem/tìm sản phẩm. Giao diện quản trị dùng JSON mẫu: sửa `categoryId`, `brandId`, `productId`, `orderId`, `cartId` theo ID thật. Nên tạo danh mục → thương hiệu → sản phẩm → ảnh và giỏ/đơn hàng → chi tiết.

## 7. Quy ước API

Mỗi resource hỗ trợ `GET /api/<resource>`, `GET /api/<resource>/{id}`, `POST /api/<resource>`, `PUT /api/<resource>/{id}`, `DELETE /api/<resource>/{id}`.

| Resource | Port | Bộ lọc GET danh sách |
|---|---:|---|
| categories, brands | 8081 | không |
| products | 8081 | name, categoryId, brandId (kết hợp) |
| product-images | 8081 | productId |
| carts | 8082 | customerId |
| cart-items | 8082 | cartId |
| orders | 8082 | status |
| order-items | 8082 | orderId |

Trả `201` khi tạo; `200` khi xem/sửa/xóa; `400` khi dữ liệu không hợp lệ; `404` khi không tìm thấy; `409` khi vi phạm ràng buộc database. DELETE trả JSON thông báo và ID.

Ví dụ tạo đơn hàng:

```json
{
  "customerName": "Nguyễn Văn A",
  "customerPhone": "0900000000",
  "shippingAddress": "TP. Hồ Chí Minh",
  "status": "PENDING",
  "items": [{"productId": 1, "productName": "Chuột không dây", "quantity": 2, "unitPrice": 150000}]
}
```

Tiền dùng `BigDecimal`, tối đa 2 chữ số thập phân. Server luôn tính `totalAmount` từ chi tiết; `totalAmount` và `createdAt` chỉ đọc. Trạng thái đơn: `PENDING`, `CONFIRMED`, `SHIPPING`, `COMPLETED`, `CANCELLED`. Lab 02 nhận tên/giá sản phẩm do người gọi cung cấp; kiểm tra tồn kho, lấy giá từ Product Service, xác thực và thanh toán sẽ triển khai sau.

PUT thay thế dữ liệu, danh sách `items`/`images` mặc định là rỗng nếu không gửi; gửi toàn bộ danh sách muốn giữ. Không chuyển ảnh/chi tiết sang cha khác qua PUT; hãy xóa rồi tạo mới. Xóa sản phẩm/giỏ/đơn sẽ xóa chi tiết thuộc nó; danh mục/thương hiệu đang có sản phẩm sẽ bị chặn xóa.

## 8. Phân tích đề tài và GitHub

`docs/PHAN_TICH.md` chứa phần phân tích A/B/C: chức năng Admin/Client, quy trình nghiệp vụ và 6 microservice dự kiến. Thiết kế 8 bảng nằm trong `docs/DATABASE.md`. Theo yêu cầu của bạn, bản bàn giao không kèm file Word.

Kiểm tra Git ở thư mục gốc, nếu chưa có:

```powershell
git init -b main
git status
git add .
git commit -m "Hoan thanh Lab 02: database va CRUD hai microservices"
```

Nếu Git yêu cầu danh tính, cấu hình `git config --local user.name "Ho ten"` và `git config --local user.email "Email GitHub"`. Tạo repository GitHub của bạn, rồi thực hiện:

```powershell
git remote add origin https://github.com/USERNAME/hotenkhongdau-microservices.git
git push -u origin main
```

Thay URL bằng repository thật. Kiểm tra `.env` và `target/` không có trong các file đã track. Project chưa được tự đăng lên GitHub.

## 9. Lỗi thường gặp

| Thông báo | Cách xử lý |
|---|---|
| `java`/`javac` không được nhận diện | Cài JDK 21+, sửa PATH/JAVA_HOME và mở lại terminal. |
| Maven không tải được dependency | Kiểm tra Internet/proxy; chạy lại wrapper khi có mạng. |
| MySQL `Connection refused` | Start MySQL trong XAMPP, kiểm tra port trong MYSQL_URL. |
| MySQL `Access denied` | Sửa MYSQL_USER/MYSQL_PASSWORD trong đúng `.env`. |
| SQL Server kết nối TCP thất bại | Bật TCP/IP cho đúng instance, đặt đúng port, restart SQL Server. |
| SQL Server `Login failed` | Kiểm tra SQL login, mật khẩu, Mixed Mode và quyền database. |
| `Cannot open database lab02_order_db` | Chạy script SQL trên đúng instance và cấp quyền login. |
| `Port 8081/8082 already in use` | Dừng bản Lab 01 hoặc ứng dụng cũ chiếm cổng rồi chạy lại. |
| Giao diện `Failed to fetch` | Kiểm tra hai backend đã Started, URL/port và log backend. |
| POST/PUT trả 400 | Đọc `error`/`details`, kiểm tra JSON, trường bắt buộc, giá và số lượng. |
