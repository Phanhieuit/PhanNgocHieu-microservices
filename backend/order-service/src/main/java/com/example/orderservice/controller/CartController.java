package com.example.orderservice.controller;


import com.example.orderservice.dto.*;
import com.example.orderservice.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController
@RequestMapping("/api/carts")
public class CartController {
    private final CartService service;
    public CartController(CartService service) { this.service=service; }
    @GetMapping public List<CartResponse> getAll(@RequestParam(required=false) Long customerId) { return service.getAll(customerId).stream().map(OrderMapper::response).toList(); }
    @GetMapping("/{id}") public CartResponse getById(@PathVariable Long id) { return OrderMapper.response(service.getById(id)); }
    @PostMapping public ResponseEntity<CartResponse> create(@Valid @RequestBody CartRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(OrderMapper.response(service.create(OrderMapper.cart(request)))); }
    @PutMapping("/{id}") public CartResponse update(@PathVariable Long id,@Valid @RequestBody CartRequest request) { return OrderMapper.response(service.update(id,OrderMapper.cart(request))); }
    @DeleteMapping("/{id}") public Map<String,Object> delete(@PathVariable Long id) { service.delete(id); return Map.of("message","Đã xóa thành công","id",id); }
}
