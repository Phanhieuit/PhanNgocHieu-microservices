package com.example.productservice.controller;

import com.example.productservice.entity.ProductImage;
import com.example.productservice.service.ProductImageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/product-images")
public class ProductImageController {

    private final ProductImageService service;

    public ProductImageController(ProductImageService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProductImage> getAll(@RequestParam(required = false) Long productId) {
        return service.getAll(productId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductImage> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping
    public ResponseEntity<ProductImage> create(@Valid @RequestBody ProductImage productImage) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(productImage));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductImage> update(@PathVariable Long id, @Valid @RequestBody ProductImage productImage) {
        return ResponseEntity.ok(service.update(id, productImage));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa hình ảnh sản phẩm thành công", "id", id));
    }
}
