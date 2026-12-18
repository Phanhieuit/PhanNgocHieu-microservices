package com.example.orderservice.controller;

import com.example.orderservice.dto.OrderDemoResponse;
import com.example.orderservice.messaging.EmailProducer;
import com.example.orderservice.service.EmailService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/demo")
public class AsyncDemoController {
    private final EmailService emailService;
    private final EmailProducer emailProducer;

    public AsyncDemoController(EmailService emailService, EmailProducer emailProducer) {
        this.emailService = emailService;
        this.emailProducer = emailProducer;
    }

    @PostMapping("/order/sync")
    public OrderDemoResponse synchronous() throws InterruptedException {
        long started = System.nanoTime();
        String thread = Thread.currentThread().getName();
        System.out.println("Bắt đầu đặt hàng; Request Thread: " + thread);
        Thread.sleep(1000);
        System.out.println("Lưu đơn hàng mô phỏng thành công");
        emailService.sendEmail("Email đồng bộ xác nhận đơn hàng");
        return new OrderDemoResponse("Đặt hàng thành công; email đã gửi", thread, null, elapsed(started));
    }

    @PostMapping("/order/async")
    public OrderDemoResponse asynchronous() throws InterruptedException {
        long started = System.nanoTime();
        String thread = Thread.currentThread().getName();
        System.out.println("Bắt đầu đặt hàng; Request Thread: " + thread);
        Thread.sleep(1000);
        System.out.println("Lưu đơn hàng mô phỏng thành công");
        emailService.sendEmailAsync("Email @Async xác nhận đơn hàng");
        return new OrderDemoResponse("Đặt hàng thành công; email đang xử lý nền", thread, null, elapsed(started));
    }

    @PostMapping("/order")
    public ResponseEntity<OrderDemoResponse> publishEmail() throws InterruptedException {
        long started = System.nanoTime();
        String thread = Thread.currentThread().getName();
        System.out.println("Bắt đầu đặt hàng; Request Thread: " + thread);
        Thread.sleep(1000);
        System.out.println("Lưu đơn hàng mô phỏng thành công");
        String eventId = UUID.randomUUID().toString();
        emailProducer.sendMessage("Email xác nhận đơn hàng " + eventId);
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(new OrderDemoResponse("Đặt hàng thành công; yêu cầu email đã được xếp hàng", thread, eventId, elapsed(started)));
    }

    private long elapsed(long started) {
        return (System.nanoTime() - started) / 1_000_000;
    }
}
