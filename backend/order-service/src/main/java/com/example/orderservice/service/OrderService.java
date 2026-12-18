package com.example.orderservice.service;


import com.example.orderservice.client.ProductClient;
import com.example.orderservice.dto.*;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.exception.ResourceNotFoundException;
import com.example.orderservice.repository.OrderRepository;
import com.example.orderservice.messaging.InventoryOutboxService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;
@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductClient productClient;
    private final InventoryOutboxService inventoryOutboxService;
    public OrderService(OrderRepository orderRepository, ProductClient productClient, InventoryOutboxService inventoryOutboxService) {
        this.orderRepository = orderRepository;
        this.productClient = productClient;
        this.inventoryOutboxService = inventoryOutboxService;
    }
    public List<Order> getAll(String status) { return status==null || status.isBlank()?orderRepository.findAll():orderRepository.findByStatusIgnoreCase(status.trim()); }
    public Order getById(Long id) { return orderRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với id = "+id)); }
    public ProductResponse getProduct(Long id) { return productClient.getById(id); }
    @Transactional public OrderResponse createOrder(OrderRequest request) {
        Order order=new Order(); order.setCustomerName(request.customerName().trim());
        order.setCustomerPhone(request.customerPhone()); order.setShippingAddress(request.shippingAddress()); order.setStatus("PENDING");
        var lines=resolveItems(order,request.items());
        order.getItems().addAll(lines);
        recalculateTotal(order);
        Order saved = orderRepository.saveAndFlush(order);
        inventoryOutboxService.enqueueReservation(saved);
        return OrderMapper.response(saved);
    }
    @Transactional public OrderResponse updateOrder(Long id,OrderUpdateRequest request) {
        Order order=getById(id);
        order.setCustomerName(request.customerName().trim()); order.setCustomerPhone(request.customerPhone());
        order.setShippingAddress(request.shippingAddress()); order.setStatus(request.status());
        return OrderMapper.response(orderRepository.saveAndFlush(order));
    }
    private List<OrderItem> resolveItems(Order order,List<OrderItemRequest> items) {
        Map<Long,ProductResponse> products=new HashMap<>(); List<OrderItem> result=new ArrayList<>();
        for(var item:items) {
            var product=products.computeIfAbsent(item.productId(),productClient::getById);
            result.add(new OrderItem(order,product.id(),product.name(),item.quantity(),product.price()));
        }
        return result;
    }
    @Transactional public void delete(Long id) { orderRepository.delete(getById(id)); }
    @Transactional public void applyInventoryResult(InventoryReservationResult result) {
        if (result == null || result.eventId() == null || result.orderId() == null
                || !("RESERVED".equals(result.status()) || "REJECTED".equals(result.status()))) {
            throw new IllegalArgumentException("Kết quả giữ kho không hợp lệ");
        }
        Order order = getById(result.orderId());
        if (!result.eventId().equals(order.getInventoryEventId())) {
            System.out.println("Bỏ qua kết quả giữ kho đã cũ cho đơn #" + result.orderId());
            return;
        }
        if (!"PENDING".equals(order.getInventoryStatus())) {
            return;
        }
        order.setInventoryStatus(result.status());
        String message = result.message() == null ? "" : result.message();
        order.setInventoryMessage(message.substring(0, Math.min(500, message.length())));
        orderRepository.save(order);
    }
    public static void recalculateTotal(Order order) {
        BigDecimal total=order.getItems().stream().map(i -> i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity()))).reduce(BigDecimal.ZERO,BigDecimal::add);
        if(total.compareTo(new BigDecimal("9999999999999.99"))>0) throw new IllegalArgumentException("Tổng tiền vượt giới hạn cho phép");
        order.setTotalAmount(total);
    }
}
