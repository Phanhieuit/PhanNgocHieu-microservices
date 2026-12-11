package com.example.orderservice.controller;


import com.example.orderservice.dto.*;
import com.example.orderservice.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/orders")
public class OrderController {
    private final OrderService service;
    public OrderController(OrderService service) { this.service=service; }
    @GetMapping public List<OrderResponse> getAll(@RequestParam(required=false) String status) { return service.getAll(status).stream().map(OrderMapper::response).toList(); }
    @GetMapping("/{id}") public OrderResponse getById(@PathVariable Long id) { return OrderMapper.response(service.getById(id)); }
    @GetMapping("/product/{id}") public ProductResponse getProduct(@PathVariable Long id) { return service.getProduct(id); }
    @PostMapping public ResponseEntity<OrderResponse> create(@Valid @RequestBody OrderRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(service.createOrder(request)); }
    @PutMapping("/{id}") public OrderResponse update(@PathVariable Long id,@Valid @RequestBody OrderUpdateRequest request) { return service.updateOrder(id,request); }
    @DeleteMapping("/{id}") public Map<String,Object> delete(@PathVariable Long id) { service.delete(id); return Map.of("message","Đã xóa đơn hàng","id",id); }
}
