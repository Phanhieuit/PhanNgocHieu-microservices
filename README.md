# Lab 03 - Giao tiếp microservices và React

Tiếp tục đề tài quản lý bán hàng phụ kiện máy tính từ Lab 02, trong chính thư mục `D:\lab02-microservices-main`. Không cần tạo lại project hoặc đổi tên database. Bản này có DTO cho cả 8 resource, Validation, xử lý lỗi thống nhất, RestClient giữa hai service, React Client và React Admin.

| Thành phần | Cổng mặc định | Dữ liệu |
|---|---:|---|
| Product Service | 8081 | MySQL `lab02_product_db` |
| Order Service | 8082 | SQL Server `lab02_order_db` |
| React + Vite | 5173 | Gọi hai service qua Axios |

## 1. Chuẩn bị cấu hình

Cần JDK 21 trở lên, Node.js 22.12 trở lên (đã kiểm thử Node 24), MySQL/XAMPP và SQL Server. Maven Wrapper đã có trong project.

```powershell
cd D:\lab02-microservices-main
powershell -ExecutionPolicy Bypass -File .\scripts\Setup.ps1
```

Script giữ nguyên `.env` đã có, tạo từ `.env.example` nếu chưa có. Sửa thông tin đăng nhập trong `.env` của hai service; không dùng mật khẩu mẫu. Cấu hình `.env` là định dạng Java properties: nếu mật khẩu có dấu gạch chéo ngược, cần viết `\\` để biểu diễn một dấu `\`.

`backend/product-service/.env`:

```dotenv
MYSQL_USER=root
MYSQL_PASSWORD=
MYSQL_URL=jdbc:mysql://localhost:3306/lab02_product_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh
SEED_DATA=true
```

`backend/order-service/.env`:

```dotenv
SQLSERVER_USER=sa
SQLSERVER_PASSWORD=mat_khau_SQL_Server_cua_ban
SQLSERVER_URL=jdbc:sqlserver://localhost:1433;databaseName=lab02_order_db;encrypt=true;trustServerCertificate=true
PRODUCT_SERVICE_URL=http://localhost:8081
```

`frontend/.env`:

```dotenv
VITE_PRODUCT_API_URL=http://localhost:8081/api
VITE_ORDER_API_URL=http://localhost:8082/api
```

Start MySQL trong XAMPP. Tạo database bằng `database/create-mysql.sql` nếu cần. Trong SSMS, chạy `database/create-sqlserver.sql` trên đúng SQL Server instance. JDBC cần TCP/IP hoạt động, đúng cổng và SQL login có quyền trên database. Đăng nhập SSMS bằng Windows Authentication chưa chứng minh SQL login dùng được cho Java. Xem [hướng dẫn database chi tiết](docs/LAB02.md#3-sql-server-cho-order-service).

Giá trị `PRODUCT_SERVICE_URL` là địa chỉ gốc, không thêm `/api`. Các địa chỉ `VITE_...` có `/api` ở cuối. Đổi `.env` frontend cần khởi động lại Vite. CORS mặc định cho localhost và 127.0.0.1 ở cổng 5173/4173, có thể đổi bằng `CORS_ALLOWED_ORIGINS` trong `.env` của từng backend.

## 2. Build và kiểm thử backend

```powershell
.\mvnw.cmd clean verify
```

Chờ **BUILD SUCCESS**. Lệnh chạy 14 test gồm nhiều yêu cầu kiểm tra DTO, CRUD 8 resource, Validation, CORS, RestClient, giá do server quyết định và rollback khi lỗi. Test dùng H2 riêng và HTTP server giả cho dependency; không yêu cầu MySQL/SQL Server và không sửa dữ liệu thật. Hai JAR được tạo trong `backend/<service>/target/`.

## 3. Khởi động cả ba thành phần

Mở ba cửa sổ PowerShell tại `D:\lab02-microservices-main`. Giữ các cửa sổ mở trong khi sử dụng.

Terminal 1 - Product Service:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\Run-Service.ps1 -Service product
```

Terminal 2 - Order Service:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\Run-Service.ps1 -Service order
```

Có thể chạy từng backend bằng `mvnw.cmd spring-boot:run` trong đúng thư mục service. Chờ log `Started ProductServiceApplication` và `Started OrderServiceApplication`.

Terminal 3 - React:

```powershell
cd frontend
npm ci
npm run dev
```

Hoặc tại thư mục gốc dùng `powershell -ExecutionPolicy Bypass -File .\scripts\Run-Frontend.ps1`.

Mở **http://localhost:5173**. Dừng bằng Ctrl+C ở từng terminal. Sau khi sửa Java, build lại trước khi dùng script chạy JAR. Nếu báo cổng đang được dùng, dừng ứng dụng Lab 02 cũ trên cổng đó.

## 4. Thử quy trình đặt hàng

1. Mở trang chủ hoặc `/products`, tìm/lọc sản phẩm theo tên, danh mục và thương hiệu.
2. Xem `/products/:id`, chọn số lượng và thêm giỏ.
3. Mở `/cart`, chỉnh số lượng, nhập tên/điện thoại/địa chỉ và xác nhận đặt hàng.
4. React chỉ gửi thông tin khách, `productId` và `quantity`. Order Service gọi Product Service lấy tên/giá, tính từng dòng và tổng, lưu Order + OrderItem trong một transaction.
5. Xem kết quả tại `/orders/:id`, giỏ được xóa sau khi tạo đơn thành công. Nếu thất bại, giỏ và biểu mẫu được giữ để thử lại.
6. Vào `/admin/orders` để xem và sửa trạng thái. `/orders` hiển thị các mã đơn đã đặt từ trình duyệt hiện tại.

Giỏ Client lưu mã và số lượng trong localStorage. CRUD `/api/carts` vẫn có trong Admin cho dữ liệu giỏ lưu tại server. Lab 03 chưa làm đăng nhập/phân quyền, thanh toán, giữ/trừ tồn kho hoặc đồng bộ nhiều thiết bị. Trạng thái đơn được kiểm tra theo tập giá trị; quy tắc chuyển trạng thái nghiệp vụ đầy đủ sẽ bổ sung sau.

## 5. Admin

`/admin` là dashboard. Các trang sau đều có danh sách, xem chi tiết, biểu mẫu thêm/sửa/xóa, tìm trong danh sách và thông báo lỗi từ backend:

- `/admin/categories`, `/admin/brands`, `/admin/products`, `/admin/product-images`
- `/admin/orders`, `/admin/order-items`, `/admin/carts`, `/admin/cart-items`

Ảnh sản phẩm dùng URL, không có chức năng upload file trong lab này. Đơn/giỏ dùng danh sách sản phẩm và số lượng; tên, giá được lấy từ Product Service ở mọi đường ghi dữ liệu. Xóa cha sẽ xóa dữ liệu chi tiết thuộc cha; xóa danh mục/thương hiệu có sản phẩm sẽ bị chặn.

Khi sửa đơn/giỏ, gửi `items` sẽ thay thế danh sách chi tiết; bỏ `items` sẽ giữ danh sách hiện có. Với sản phẩm, bỏ `images` giữ ảnh cũ, gửi `images: []` sẽ xóa hết ảnh. Không chuyển một chi tiết/ảnh sang bản ghi cha khác qua PUT: xóa rồi tạo mới nếu cần.

## 6. Postman và API

Import **`postman/Lab03.postman_collection.json`**, chọn Run collection theo thứ tự. Có **59 request**, tự lưu ID, kiểm tra giá hiện tại/tổng tiền/rollback và dọn các bản ghi thử do collection tạo. Chạy trên database lab; dừng giữa chừng có thể để lại dữ liệu thử. `Lab02.postman_collection.json` chỉ là tài liệu lịch sử vì hợp đồng tạo đơn đã thay đổi.

Kiểm tra giao tiếp:

```powershell
Invoke-RestMethod http://localhost:8082/api/orders/product/1
```

Ví dụ POST `http://localhost:8082/api/orders`:

```json
{
  "customerName": "Khách hàng mẫu",
  "customerPhone": "0900000000",
  "shippingAddress": "TP. Hồ Chí Minh",
  "items": [{"productId": 1, "quantity": 2}]
}
```

Thay productId bằng ID thật. Không cần gửi tên sản phẩm, đơn giá, tổng tiền hoặc trạng thái: backend lấy giá qua RestClient, tính tổng và đặt trạng thái ban đầu `PENDING`. Các trường này do client chèn thêm không được dùng khi tạo đơn.

Tám resource vẫn hỗ trợ `GET /api/<resource>`, `GET /api/<resource>/{id}`, `POST`, `PUT /{id}` và `DELETE /{id}`. Tất cả request/response đi qua DTO, không trả đồ thị Entity. Request item lồng chỉ có `productId`, `quantity`; item CRUD riêng có thêm `orderId` hoặc `cartId`.

Lỗi thống nhất có `timestamp`, `status`, `message`, `path`, `errors`. HTTP: 201 tạo; 200 xem/sửa/xóa; 400 dữ liệu sai; 404 không tìm thấy; 409 ràng buộc DB; 503 không kết nối/timeout Product Service; 502 dependency trả lỗi/dữ liệu bất thường. Backend không chuyển tiếp nội dung lỗi nội bộ của dependency.

Để thử 503: giữ Order chạy, dừng Product rồi chạy collection **`Lab03-service-down.postman_collection.json`**; sau đó khởi động lại Product. Đơn lỗi không được lưu dở.

Có thể chạy lại collection không cần Postman bằng Node:

```powershell
node .\scripts\Test-Api.mjs
```

Mặc định gọi cổng 8081/8082. Có thể đặt biến môi trường `PRODUCT_API_URL`/`ORDER_API_URL` (địa chỉ gốc, không `/api`) khi kiểm tra ở cổng khác.

## 7. Dữ liệu mẫu và cấu trúc

`SEED_DATA=true` tạo 5 danh mục, 5 thương hiệu, 10 sản phẩm và 10 ảnh SVG khi database Product trống. Không ghi đè dữ liệu đã có. Đơn hàng được tạo qua nghiệp vụ đặt hàng. Nếu database Lab 02 đã có dữ liệu, tiếp tục dùng hoặc thêm dữ liệu bằng Admin; không cần xóa database.

```text
backend/product-service/  Entity, Repository, Service, Controller, DTO, CORS, seed
backend/order-service/    Entity, Repository, Service, Controller, DTO, ProductClient
frontend/src/
  components/  layouts/  pages/admin/  pages/client/  routes/  services/  store/
postman/                  Collections Lab 02 và Lab 03
docs/LAB03.md             Đối chiếu yêu cầu A-E, hợp đồng và kiểm thử
```

Frontend build: `cd frontend`, `npm run build`; bản tĩnh ở `frontend/dist/`. `npm run preview` mở bản build ở cổng 4173. Bản deploy tĩnh cần cấu hình SPA fallback về index.html cho các route React.

## 8. Lab 04: @Async và RabbitMQ

Lab 04 được triển khai trong cùng project. Xem [docs/LAB04.md](docs/LAB04.md). Tóm tắt cách chạy:

1. Cài Erlang/OTP, RabbitMQ Server và bật Management Plugin trên Windows.
2. Chạy `powershell -ExecutionPolicy Bypass -File .\scripts\Check-RabbitMQ.ps1`; cần có cổng 5672 và 15672.
3. Thêm biến RabbitMQ trong hai `.env` theo `.env.example`, rồi khởi động lại hai service.
4. Import `postman/Lab04.postman_collection.json`, hoặc gọi `POST http://localhost:8082/api/demo/order`.
5. Theo dõi các queue `inventory.reservation.request`, `order.inventory.result`, `email.queue` và DLQ tại http://localhost:15672.

Order Service dùng outbox để giữ message sau khi lưu đơn. Product Service nhận JSON, kiểm tra tồn kho bằng transaction, chống trừ lặp và trả `RESERVED`/`REJECTED`. Khi chưa cài RabbitMQ, đặt `RABBIT_ENABLED=false` và `RABBIT_CONSUMER_ENABLED=false` để chạy riêng Lab 03; luồng RabbitMQ thật sẽ không hoạt động.

## 9. GitHub

Repository đang dùng: https://github.com/Phanhieuit/PhanNgocHieu-microservices.git. `.env`, `target/`, `node_modules/` và `dist/` bị bỏ qua; `.env.example` và package-lock được lưu. Sau khi kiểm tra thay đổi, cập nhật GitHub bằng:

```powershell
git status
git add .
git commit -m "Hoan thanh Lab 03: DTO RestClient va React"
git push
```

Nếu thay đổi đã được commit cục bộ thì chỉ cần `git push`. Không tạo file Word theo yêu cầu của bạn. Xem [đối chiếu Lab 03](docs/LAB03.md) và [thiết kế database](docs/DATABASE.md).
