# Lab 04 - Giao tiếp bất đồng bộ với RabbitMQ

Lab 04 tiếp tục đề tài bán hàng của Lab 03. Quy trình bất đồng bộ được chọn:

**Order Service phát yêu cầu giữ tồn kho → Product Service xử lý tồn kho → Product Service trả kết quả → Order Service cập nhật trạng thái.**

| Thành phần | Vai trò |
|---|---|
| Producer | Order Service, tạo `InventoryReservationRequested` sau khi lưu đơn |
| Consumer | Product Service, kiểm tra và trừ tồn kho bằng transaction |
| Exchange | `sales.events`, Direct, durable |
| Queue yêu cầu | `inventory.reservation.request` |
| Queue kết quả | `order.inventory.result` |
| Routing key yêu cầu | `inventory.reserve.requested` |
| Routing key kết quả | `inventory.reserve.result` |
| Dead-letter exchange | `sales.dead-letter` |
| Dead-letter queues | `inventory.reservation.request.dlq`, `order.inventory.result.dlq`, `email.dlq` |

## 1. Cài RabbitMQ trên Windows

Theo PDF, cài Erlang/OTP trước, sau đó RabbitMQ Server. Mở PowerShell kiểm tra:

```powershell
cd D:\\lab02-microservices-main
powershell -ExecutionPolicy Bypass -File .\\scripts\\Check-RabbitMQ.ps1
```

RabbitMQ cần lắng nghe cổng **5672**; giao diện quản trị cần cổng **15672**. Nếu management plugin chưa bật, chạy lệnh RabbitMQ Shell tương ứng:

```powershell
rabbitmq-plugins enable rabbitmq_management
```

Mở http://localhost:15672, dùng `guest`/`guest` cho máy local. Nếu RabbitMQ không chạy, backend vẫn có thể chạy các test H2 với `app.rabbit.enabled=false`, nhưng luồng message thật sẽ không hoạt động.

## 2. Chạy service với RabbitMQ

Thêm các biến sau vào `.env` của cả hai service nếu cần đổi mặc định:

```dotenv
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
RABBITMQ_USER=guest
RABBITMQ_PASSWORD=guest
RABBIT_ENABLED=true
RABBIT_CONSUMER_ENABLED=true
```

Mở hai backend như Lab 03. Cả hai service phải dùng cùng RabbitMQ virtual host và credentials. Order Service tạo đơn sẽ lưu outbox trong database trước; `OutboxPublisher` đọc bản ghi pending, publish persistent JSON và chờ publisher confirm. Nếu RabbitMQ tạm dừng, outbox giữ message và retry với backoff; không mất yêu cầu sau khi HTTP trả thành công.

Product Service nhận message, validate event, khóa các product bằng pessimistic write, kiểm tra tất cả số lượng rồi mới trừ kho. Nó lưu `inventory_reservations` với `eventId` và `orderId`; message gửi lại không trừ kho lần hai. Kết quả `RESERVED` hoặc `REJECTED` được gửi về Order Service. Order cập nhật `inventoryStatus` và `inventoryMessage`, bỏ qua kết quả cũ hoặc trùng.

## 3. Kiểm tra đồng bộ, @Async và RabbitMQ

Order Service có ba endpoint demo:

```text
POST http://localhost:8082/api/demo/order/sync   ~6 giây
POST http://localhost:8082/api/demo/order/async  ~1 giây, email chạy trên email-task-*
POST http://localhost:8082/api/demo/order        ~1 giây, message vào email.queue
```

Không gửi body. Endpoint Rabbit trả HTTP `202 Accepted`, `eventId` và `responseTimeMs`. Consumer email mô phỏng 5 giây bằng `Thread.sleep`; khi xử lý lỗi hoặc bị interrupt, message bị reject và chuyển dead-letter, không requeue vô hạn.

## 4. Thử quy trình đặt hàng

1. Bật RabbitMQ, Product Service và Order Service.
2. Gửi:

```powershell
Invoke-RestMethod -Method Post http://localhost:8082/api/orders `
  -ContentType 'application/json' `
  -Body '{"customerName":"Rabbit test","items":[{"productId":1,"quantity":1}]}'
```

3. Response ban đầu có `inventoryStatus: "PENDING"` và `inventoryEventId`.
4. Theo dõi terminal Product Service: consumer nhận event, kiểm tra tồn kho và trả kết quả.
5. GET lại `http://localhost:8082/api/orders/{id}`. Trạng thái giữ kho chuyển thành `RESERVED` hoặc `REJECTED`; sản phẩm chỉ giảm quantity khi `RESERVED`.
6. Gọi lại cùng message/event bằng RabbitMQ UI hoặc tool test: `inventory_reservations` chống trừ kho lặp.

Nếu tạo đơn khi Product Consumer tắt, message vẫn nằm trong `inventory.reservation.request`. Khi bật consumer lại, message chờ được xử lý. Để tạm dừng consumer mà vẫn cho producer chạy, đặt `RABBIT_CONSUMER_ENABLED=false` trong Product Service và khởi động lại riêng service đó. Đặt lại `true` rồi restart để xử lý backlog.

## 5. String và JSON message

`POST /api/demo/order` gửi String vào `email.queue`. Luồng giữ tồn kho dùng JSON record. `JacksonJsonMessageConverter` và trusted package chỉ nhận DTO trong `com.example.*.dto`; payload sai schema bị reject và chuyển DLQ. Không dùng Java native serialization trong message.

## 6. Kiểm thử

```powershell
cd D:\\lab02-microservices-main
.\\mvnw.cmd clean verify
cd frontend
npm.cmd run build
```

Test H2 tự động không cần RabbitMQ; cấu hình test đặt `app.rabbit.enabled=false`. Chúng xác nhận phần Lab 03 không bị hỏng. Test end-to-end RabbitMQ cần Rabbit Server thật: kiểm tra queue `inventory.reservation.request`, `order.inventory.result`, `email.queue`, các DLQ, Ready/Unacked/Consumers và gửi nhiều request liên tiếp.

RabbitMQ chưa được cài trong môi trường kiểm thử hiện tại, nên không khẳng định trạng thái queue thật cho đến khi bạn cài server trên Windows. Khi RabbitMQ chưa chạy, `Run-Service.ps1` sẽ báo lỗi kết nối; đó là dấu hiệu cần bật service, không phải lỗi database.

## 7. Kiểm tra kết quả trong RabbitMQ Management

Trong **Queues and Streams**, quan sát:

- `Ready`: message đang chờ consumer.
- `Unacked`: consumer đã nhận nhưng chưa xác nhận.
- `Consumers`: số consumer đang lắng nghe.
- `inventory.reservation.request.dlq`, `order.inventory.result.dlq`, `email.dlq`: message bị reject sau retry.

Tạo nhiều request đồng thời bằng Postman Runner. Tạm dừng Product Consumer bằng `RABBIT_CONSUMER_ENABLED=false`, restart Product Service, rồi tạo đơn: message phải tăng ở `inventory.reservation.request`. Bật lại consumer và restart, message phải giảm về 0 sau khi xử lý. Không xóa message thủ công trước khi kiểm tra các trường hợp này.

## 8. Giới hạn và an toàn dữ liệu

Outbox bảo vệ message sau khi Order commit; publisher confirm bảo vệ việc broker nhận message. Inventory reservation idempotency bảo vệ gửi lại. Luồng chưa có saga hoàn hàng tự động khi đơn bị hủy sau khi giữ kho, chưa có TTL reservation hoặc thanh toán. Đây là phần có thể mở rộng ở lab sau. Mật khẩu RabbitMQ và database chỉ để trong `.env`, không commit.
