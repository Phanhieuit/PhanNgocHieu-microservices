package com.example.orderservice.controller;


import com.example.orderservice.dto.*;
import com.example.orderservice.service.OrderItemService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController
@RequestMapping("/api/order-items")
public class OrderItemController {
    private final OrderItemService service;
    public OrderItemController(OrderItemService service) { this.service=service; }
    @GetMapping public List<OrderItemResponse> getAll(@RequestParam(required=false) Long orderId) { return service.getAll(orderId).stream().map(OrderMapper::response).toList(); }
    @GetMapping("/{id}") public OrderItemResponse getById(@PathVariable Long id) { return OrderMapper.response(service.getById(id)); }
    @PostMapping public ResponseEntity<OrderItemResponse> create(@Valid @RequestBody OrderItemWriteRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(OrderMapper.response(service.create(OrderMapper.orderItem(request)))); }
    @PutMapping("/{id}") public OrderItemResponse update(@PathVariable Long id,@Valid @RequestBody OrderItemWriteRequest request) { return OrderMapper.response(service.update(id,OrderMapper.orderItem(request))); }
    @DeleteMapping("/{id}") public Map<String,Object> delete(@PathVariable Long id) { service.delete(id); return Map.of("message","Đã xóa thành công","id",id); }
}
