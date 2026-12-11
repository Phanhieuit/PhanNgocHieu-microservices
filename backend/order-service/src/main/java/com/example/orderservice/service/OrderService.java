package com.example.orderservice.service;

import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.exception.ResourceNotFoundException;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<Order> getAll(String status) {
        if (status != null && !status.isBlank()) {
            return orderRepository.findByStatusIgnoreCase(status.trim());
        }
        return orderRepository.findAll();
    }

    public Order getById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với id = " + id));
    }

    @Transactional
    public Order create(Order order) {
        order.setId(null);
        order.setCustomerName(order.getCustomerName().trim());
        if (order.getStatus() == null || order.getStatus().isBlank()) {
            order.setStatus("PENDING");
        } else {
            order.setStatus(order.getStatus().trim().toUpperCase(Locale.ROOT));
        }

        if (order.getItems() != null && !order.getItems().isEmpty()) {
            for (OrderItem item : order.getItems()) {
                item.setId(null);
                item.setOrder(order);
            }
            recalculateTotal(order);
        }
        recalculateTotal(order);

        return orderRepository.save(order);
    }

    @Transactional
    public Order update(Long id, Order payload) {
        Order existing = getById(id);
        existing.setCustomerName(payload.getCustomerName().trim());
        existing.setCustomerPhone(payload.getCustomerPhone());
        existing.setShippingAddress(payload.getShippingAddress());

        if (payload.getStatus() != null && !payload.getStatus().isBlank()) {
            existing.setStatus(payload.getStatus().trim().toUpperCase(Locale.ROOT));
        }

        if (payload.getItems() != null) {
            existing.getItems().clear();
            for (OrderItem item : payload.getItems()) {
                item.setId(null);
                item.setOrder(existing);
                existing.getItems().add(item);
            }
            recalculateTotal(existing);
        }
        recalculateTotal(existing);

        return orderRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Order existing = getById(id);
        orderRepository.delete(existing);
    }

    public static void recalculateTotal(Order order) {
        BigDecimal total = BigDecimal.ZERO;
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                if (item.getUnitPrice() != null && item.getQuantity() != null) {
                    BigDecimal lineTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    total = total.add(lineTotal);
                }
            }
        }
        order.setTotalAmount(total);
    }
}
