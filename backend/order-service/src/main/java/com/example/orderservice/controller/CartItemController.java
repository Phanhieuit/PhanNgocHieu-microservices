package com.example.orderservice.controller;


import com.example.orderservice.dto.*;
import com.example.orderservice.service.CartItemService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController
@RequestMapping("/api/cart-items")
public class CartItemController {
    private final CartItemService service;
    public CartItemController(CartItemService service) { this.service=service; }
    @GetMapping public List<CartItemResponse> getAll(@RequestParam(required=false) Long cartId) { return service.getAll(cartId).stream().map(OrderMapper::response).toList(); }
    @GetMapping("/{id}") public CartItemResponse getById(@PathVariable Long id) { return OrderMapper.response(service.getById(id)); }
    @PostMapping public ResponseEntity<CartItemResponse> create(@Valid @RequestBody CartItemWriteRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(OrderMapper.response(service.create(OrderMapper.cartItem(request)))); }
    @PutMapping("/{id}") public CartItemResponse update(@PathVariable Long id,@Valid @RequestBody CartItemWriteRequest request) { return OrderMapper.response(service.update(id,OrderMapper.cartItem(request))); }
    @DeleteMapping("/{id}") public Map<String,Object> delete(@PathVariable Long id) { service.delete(id); return Map.of("message","Đã xóa thành công","id",id); }
}
