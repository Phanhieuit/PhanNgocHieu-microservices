package com.example.orderservice.dto;


import com.example.orderservice.entity.*;
import java.math.BigDecimal;
import java.util.*;
public final class OrderMapper {
    private OrderMapper() {}
    private static BigDecimal total(BigDecimal price,Integer qty) { return price==null?BigDecimal.ZERO:price.multiply(BigDecimal.valueOf(qty)); }
    public static OrderItemResponse response(OrderItem e) { return new OrderItemResponse(e.getId(),e.getOrder().getId(),e.getProductId(),e.getProductName(),e.getQuantity(),e.getUnitPrice(),total(e.getUnitPrice(),e.getQuantity())); }
    public static CartItemResponse response(CartItem e) { return new CartItemResponse(e.getId(),e.getCart().getId(),e.getProductId(),e.getProductName(),e.getQuantity(),e.getUnitPrice(),total(e.getUnitPrice(),e.getQuantity())); }
    public static OrderResponse response(Order e) { return new OrderResponse(e.getId(),e.getCustomerName(),e.getCustomerPhone(),e.getShippingAddress(),e.getStatus(),e.getInventoryStatus(),e.getInventoryMessage(),e.getTotalAmount(),e.getCreatedAt(),e.getItems().stream().map(OrderMapper::response).toList()); }
    public static CartResponse response(Cart e) { var items=e.getItems()==null?List.<CartItemResponse>of():e.getItems().stream().map(OrderMapper::response).toList(); return new CartResponse(e.getId(),e.getCustomerId(),e.getCustomerName(),e.getCreatedAt(),items.stream().map(CartItemResponse::lineTotal).reduce(BigDecimal.ZERO,BigDecimal::add),items); }
    public static Cart cart(CartRequest r) {
        Cart e=new Cart(r.customerId(),r.customerName());
        e.setItems(r.items()==null?null:new ArrayList<>(r.items().stream().map(i -> new CartItem(e,i.productId(),null,i.quantity(),null)).toList())); return e;
    }
    public static CartItem cartItem(CartItemWriteRequest r) { CartItem e=new CartItem(null,r.productId(),null,r.quantity(),null); e.setCartId(r.cartId()); return e; }
    public static OrderItem orderItem(OrderItemWriteRequest r) { OrderItem e=new OrderItem(null,r.productId(),null,r.quantity(),null); e.setOrderId(r.orderId()); return e; }
}
