package com.example.orderservice.service;

import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.exception.ResourceNotFoundException;
import com.example.orderservice.repository.OrderItemRepository;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Service;
import com.example.orderservice.client.ProductClient;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class OrderItemService {
    private final ProductClient productClient;

    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;

    public OrderItemService(OrderItemRepository orderItemRepository, OrderRepository orderRepository,ProductClient productClient) {
        this.productClient=productClient;
        this.orderItemRepository = orderItemRepository;
        this.orderRepository = orderRepository;
    }

    public List<OrderItem> getAll(Long orderId) {
        if (orderId != null) {
            return orderItemRepository.findByOrder_Id(orderId);
        }
        return orderItemRepository.findAll();
    }

    public OrderItem getById(Long id) {
        return orderItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chi tiết đơn hàng với id = " + id));
    }

    @Transactional
    public OrderItem create(OrderItem item) {
        Order order = resolveOrder(item);
        var product=productClient.getById(item.getProductId());
        item.setProductName(product.name()); item.setUnitPrice(product.price());
        item.setId(null);
        item.setOrder(order);
        OrderItem saved = orderItemRepository.save(item);
        if (!order.getItems().contains(saved)) {
            order.getItems().add(saved);
        }
        OrderService.recalculateTotal(order);
        orderRepository.save(order);
        return saved;
    }

    @Transactional
    public OrderItem update(Long id, OrderItem payload) {
        OrderItem existing = getById(id);
        Order currentOrder = existing.getOrder();

        existing.setProductId(payload.getProductId());
        var product=productClient.getById(payload.getProductId());
        existing.setProductName(product.name());
        existing.setQuantity(payload.getQuantity());
        existing.setUnitPrice(product.price());

        Long requestedOrderId = extractOrderId(payload);
        if (requestedOrderId != null && (currentOrder == null || !Objects.equals(currentOrder.getId(), requestedOrderId))) {
            throw new IllegalArgumentException("Không được chuyển chi tiết sang đơn hàng khác; hãy xóa rồi tạo mới");
        }

        OrderItem saved = orderItemRepository.save(existing);
        if (currentOrder != null) {
            OrderService.recalculateTotal(currentOrder);
            orderRepository.save(currentOrder);
        }
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        OrderItem existing = getById(id);
        Order order = existing.getOrder();
        if (order != null) {
            order.getItems().removeIf(i -> Objects.equals(i.getId(), id));
            OrderService.recalculateTotal(order);
            orderRepository.save(order);
        } else {
            orderItemRepository.delete(existing);
        }
    }

    private Order resolveOrder(OrderItem item) {
        Long orderId = extractOrderId(item);
        if (orderId == null) {
            throw new IllegalArgumentException("orderId không được để trống");
        }
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với id = " + orderId));
    }

    private Long extractOrderId(OrderItem item) {
        if (item.getOrderId() != null) {
            return item.getOrderId();
        }
        if (item.getOrder() != null) {
            return item.getOrder().getId();
        }
        return null;
    }
}
