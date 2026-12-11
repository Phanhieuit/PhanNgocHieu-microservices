package com.example.productservice.controller;


import com.example.productservice.dto.*;
import com.example.productservice.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService service;
    public ProductController(ProductService service) { this.service=service; }
    @GetMapping public List<ProductResponse> getAll(@RequestParam(required=false) String name,@RequestParam(required=false) Long categoryId,@RequestParam(required=false) Long brandId) { return service.getAll(name,categoryId,brandId).stream().map(ProductMapper::response).toList(); }
    @GetMapping("/{id}") public ProductResponse getById(@PathVariable Long id) { return ProductMapper.response(service.getById(id)); }
    @PostMapping public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(ProductMapper.response(service.create(ProductMapper.product(request)))); }
    @PutMapping("/{id}") public ProductResponse update(@PathVariable Long id,@Valid @RequestBody ProductRequest request) { return ProductMapper.response(service.update(id,ProductMapper.product(request))); }
    @DeleteMapping("/{id}") public Map<String,Object> delete(@PathVariable Long id) { service.delete(id); return Map.of("message","Đã xóa thành công","id",id); }
}
