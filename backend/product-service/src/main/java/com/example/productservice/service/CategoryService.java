package com.example.productservice.service;

import com.example.productservice.entity.Category;
import com.example.productservice.exception.ResourceNotFoundException;
import com.example.productservice.repository.CategoryRepository;
import com.example.productservice.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    public List<Category> getAll() {
        return categoryRepository.findAll();
    }

    public Category getById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục với id = " + id));
    }

    public Category create(Category category) {
        String name = category.getName().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("Tên danh mục đã tồn tại: " + name);
        }
        category.setId(null);
        category.setName(name);
        return categoryRepository.save(category);
    }

    public Category update(Long id, Category payload) {
        Category existing = getById(id);
        String name = payload.getName().trim();
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new IllegalArgumentException("Tên danh mục đã tồn tại: " + name);
        }
        existing.setName(name);
        existing.setDescription(payload.getDescription());
        return categoryRepository.save(existing);
    }

    public void delete(Long id) {
        Category existing = getById(id);
        if (productRepository.existsByCategory_Id(id)) {
            throw new IllegalArgumentException("Không thể xóa danh mục đang có sản phẩm liên kết");
        }
        categoryRepository.delete(existing);
    }
}
