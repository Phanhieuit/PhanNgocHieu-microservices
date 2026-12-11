package com.example.productservice.controller;


import com.example.productservice.dto.*;
import com.example.productservice.service.ProductImageService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController
@RequestMapping("/api/product-images")
public class ProductImageController {
    private final ProductImageService service;
    public ProductImageController(ProductImageService service) { this.service=service; }
    @GetMapping public List<ProductImageResponse> getAll(@RequestParam(required=false) Long productId) { return service.getAll(productId).stream().map(ProductMapper::response).toList(); }
    @GetMapping("/{id}") public ProductImageResponse getById(@PathVariable Long id) { return ProductMapper.response(service.getById(id)); }
    @PostMapping public ResponseEntity<ProductImageResponse> create(@Valid @RequestBody ProductImageRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(ProductMapper.response(service.create(ProductMapper.image(request)))); }
    @PutMapping("/{id}") public ProductImageResponse update(@PathVariable Long id,@Valid @RequestBody ProductImageRequest request) { return ProductMapper.response(service.update(id,ProductMapper.image(request))); }
    @DeleteMapping("/{id}") public Map<String,Object> delete(@PathVariable Long id) { service.delete(id); return Map.of("message","Đã xóa thành công","id",id); }
}
