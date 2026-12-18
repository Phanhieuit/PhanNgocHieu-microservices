package com.example.orderservice.messaging;

import com.example.orderservice.config.RabbitMQNames;
import com.example.orderservice.dto.InventoryReservationResult;
import com.example.orderservice.service.OrderService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.rabbit.enabled", havingValue = "true", matchIfMissing = true)
public class InventoryResultConsumer {
    private final OrderService orderService;

    public InventoryResultConsumer(OrderService orderService) { this.orderService = orderService; }

    @RabbitListener(queues = RabbitMQNames.RESERVATION_RESULT_QUEUE)
    public void receive(InventoryReservationResult result) {
        System.out.println("Order Consumer - Kết quả giữ kho đơn #" + result.orderId() + ": " + result.status());
        orderService.applyInventoryResult(result);
    }
}
