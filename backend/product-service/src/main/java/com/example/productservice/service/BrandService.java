package com.example.productservice.service;

import com.example.productservice.entity.Brand;
import com.example.productservice.exception.ResourceNotFoundException;
import com.example.productservice.repository.BrandRepository;
import com.example.productservice.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BrandService {

    private final BrandRepository brandRepository;
    private final ProductRepository productRepository;

    public BrandService(BrandRepository brandRepository, ProductRepository productRepository) {
        this.brandRepository = brandRepository;
        this.productRepository = productRepository;
    }

    public List<Brand> getAll() {
        return brandRepository.findAll();
    }

    public Brand getById(Long id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thương hiệu với id = " + id));
    }

    public Brand create(Brand brand) {
        String name = brand.getName().trim();
        if (brandRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("Tên thương hiệu đã tồn tại: " + name);
        }
        brand.setId(null);
        brand.setName(name);
        return brandRepository.save(brand);
    }

    public Brand update(Long id, Brand payload) {
        Brand existing = getById(id);
        String name = payload.getName().trim();
        if (brandRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new IllegalArgumentException("Tên thương hiệu đã tồn tại: " + name);
        }
        existing.setName(name);
        existing.setDescription(payload.getDescription());
        return brandRepository.save(existing);
    }

    public void delete(Long id) {
        Brand existing = getById(id);
        if (productRepository.existsByBrand_Id(id)) {
            throw new IllegalArgumentException("Không thể xóa thương hiệu đang có sản phẩm liên kết");
        }
        brandRepository.delete(existing);
    }
}
