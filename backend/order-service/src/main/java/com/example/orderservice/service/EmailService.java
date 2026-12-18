package com.example.orderservice.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.util.concurrent.CompletableFuture;

@Service
public class EmailService {
    public void sendEmail(String message) throws InterruptedException {
        System.out.println("Bắt đầu gửi Email: " + message);
        System.out.println("Email Thread: " + Thread.currentThread().getName());
        Thread.sleep(5000);
        System.out.println("Gửi Email thành công: " + message);
    }

    @Async("emailTaskExecutor")
    public CompletableFuture<Void> sendEmailAsync(String message) {
        try {
            sendEmail(message);
            return CompletableFuture.completedFuture(null);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return CompletableFuture.failedFuture(ex);
        }
    }
}
