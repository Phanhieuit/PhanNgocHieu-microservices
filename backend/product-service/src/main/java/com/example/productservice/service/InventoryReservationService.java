package com.example.productservice.service;

import com.example.productservice.dto.InventoryReservationItem;
import com.example.productservice.dto.InventoryReservationRequested;
import com.example.productservice.dto.InventoryReservationResult;
import com.example.productservice.entity.InventoryReservation;
import com.example.productservice.repository.InventoryReservationRepository;
import com.example.productservice.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.*;

@Service
public class InventoryReservationService {
    private final ProductRepository productRepository;
    private final InventoryReservationRepository reservationRepository;

    public InventoryReservationService(ProductRepository productRepository,
                                       InventoryReservationRepository reservationRepository) {
        this.productRepository = productRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public InventoryReservationResult reserve(InventoryReservationRequested event) {
        Optional<InventoryReservation> duplicate = reservationRepository.findById(event.eventId());
        if (duplicate.isEmpty()) duplicate = reservationRepository.findByOrderId(event.orderId());
        if (duplicate.isPresent()) {
            InventoryReservation prior = duplicate.get();
            return result(event.eventId(), event.orderId(), prior.getStatus(), prior.getMessage());
        }

        Map<Long, Integer> quantities = aggregate(event.items());
        if (quantities == null || quantities.isEmpty() || quantities.size() > 100) {
            return record(event, "REJECTED", "Danh sách sản phẩm yêu cầu giữ kho không hợp lệ");
        }
        List<com.example.productservice.entity.Product> products = productRepository.findAllForInventoryUpdate(quantities.keySet());
        Map<Long, com.example.productservice.entity.Product> byId = new HashMap<>();
        products.forEach(product -> byId.put(product.getId(), product));
        if (byId.size() != quantities.size()) {
            return record(event, "REJECTED", "Một hoặc nhiều sản phẩm không còn tồn tại");
        }
        for (var entry : quantities.entrySet()) {
            var product = byId.get(entry.getKey());
            if (product.getQuantity() == null || product.getQuantity() < entry.getValue()) {
                return record(event, "REJECTED", "Không đủ tồn kho cho sản phẩm: " + product.getName());
            }
        }
        for (var entry : quantities.entrySet()) {
            var product = byId.get(entry.getKey());
            product.setQuantity(product.getQuantity() - entry.getValue());
        }
        productRepository.saveAll(products);
        return record(event, "RESERVED", "Đã giữ tồn kho cho đơn hàng #" + event.orderId());
    }

    private Map<Long, Integer> aggregate(List<InventoryReservationItem> items) {
        if (items == null || items.isEmpty() || items.size() > 100) return null;
        Map<Long, Integer> totals = new TreeMap<>();
        for (InventoryReservationItem item : items) {
            if (item == null || item.productId() == null || item.productId() < 1
                    || item.quantity() == null || item.quantity() < 1 || item.quantity() > 10000) return null;
            try {
                int total = Math.addExact(totals.getOrDefault(item.productId(), 0), item.quantity());
                if (total > 10000) return null;
                totals.put(item.productId(), total);
            } catch (ArithmeticException ex) {
                return null;
            }
        }
        return totals;
    }

    private InventoryReservationResult record(InventoryReservationRequested event, String status, String message) {
        reservationRepository.save(new InventoryReservation(event.eventId(), event.orderId(), status, message));
        return result(event.eventId(), event.orderId(), status, message);
    }

    private InventoryReservationResult result(String eventId, Long orderId, String status, String message) {
        return new InventoryReservationResult(eventId, orderId, status, message, Instant.now());
    }
}
