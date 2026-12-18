package com.example.orderservice.messaging;

import com.example.orderservice.config.RabbitMQNames;
import com.example.orderservice.dto.InventoryReservationItem;
import com.example.orderservice.dto.InventoryReservationRequested;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OutboxEvent;
import com.example.orderservice.repository.OutboxEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.UUID;

@Service
public class InventoryOutboxService {
    private final OutboxEventRepository repository;
    private final ObjectMapper objectMapper;

    public InventoryOutboxService(OutboxEventRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public String enqueueReservation(Order order) {
        String eventId = UUID.randomUUID().toString();
        var items = order.getItems().stream()
                .map(item -> new InventoryReservationItem(item.getProductId(), item.getQuantity()))
                .toList();
        var event = new InventoryReservationRequested(eventId, order.getId(), items, Instant.now());
        try {
            repository.save(new OutboxEvent(eventId, RabbitMQNames.RESERVATION_REQUEST_KEY,
                    objectMapper.writeValueAsString(event)));
        } catch (JacksonException ex) {
            throw new IllegalStateException("Không thể tạo thông điệp yêu cầu giữ tồn kho", ex);
        }
        order.setInventoryEventId(eventId);
        order.setInventoryStatus("PENDING");
        order.setInventoryMessage("Đang chờ Inventory Service giữ hàng");
        return eventId;
    }
}
