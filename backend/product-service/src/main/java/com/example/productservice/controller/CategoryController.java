package com.example.productservice.controller;


import com.example.productservice.dto.*;
import com.example.productservice.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService service;
    public CategoryController(CategoryService service) { this.service=service; }
    @GetMapping public List<LookupResponse> getAll() { return service.getAll().stream().map(ProductMapper::response).toList(); }
    @GetMapping("/{id}") public LookupResponse getById(@PathVariable Long id) { return ProductMapper.response(service.getById(id)); }
    @PostMapping public ResponseEntity<LookupResponse> create(@Valid @RequestBody LookupRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(ProductMapper.response(service.create(ProductMapper.category(request)))); }
    @PutMapping("/{id}") public LookupResponse update(@PathVariable Long id,@Valid @RequestBody LookupRequest request) { return ProductMapper.response(service.update(id,ProductMapper.category(request))); }
    @DeleteMapping("/{id}") public Map<String,Object> delete(@PathVariable Long id) { service.delete(id); return Map.of("message","Đã xóa thành công","id",id); }
}
