package com.example.productservice.service;

import com.example.productservice.entity.Brand;
import com.example.productservice.entity.Category;
import com.example.productservice.entity.Product;
import com.example.productservice.entity.ProductImage;
import com.example.productservice.exception.ResourceNotFoundException;
import com.example.productservice.repository.BrandRepository;
import com.example.productservice.repository.CategoryRepository;
import com.example.productservice.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            BrandRepository brandRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
    }

    public List<Product> getAll(String name, Long categoryId, Long brandId) {
        return productRepository.search(name == null || name.isBlank() ? null : name.trim(), categoryId, brandId);
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với id = " + id));
    }

    @Transactional
    public Product create(Product product) {
        product.setId(null);
        product.setName(product.getName().trim());
        if (product.getQuantity() == null) {
            product.setQuantity(0);
        }

        product.setCategory(resolveCategory(product));
        product.setBrand(resolveBrand(product));

        if (product.getImages() != null) {
            for (ProductImage image : product.getImages()) {
                image.setId(null);
                image.setProduct(product);
            }
        }

        return productRepository.save(product);
    }

    @Transactional
    public Product update(Long id, Product payload) {
        Product existing = getById(id);
        existing.setName(payload.getName().trim());
        existing.setPrice(payload.getPrice());
        existing.setQuantity(payload.getQuantity() != null ? payload.getQuantity() : existing.getQuantity());
        existing.setDescription(payload.getDescription());
        existing.setCategory(resolveCategory(payload));
        existing.setBrand(resolveBrand(payload));
        if (payload.getImages() != null) {
            existing.getImages().clear();
            for (ProductImage image : payload.getImages()) {
                image.setId(null);
                image.setProduct(existing);
                existing.getImages().add(image);
            }
        }

        return productRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Product existing = getById(id);
        productRepository.delete(existing);
    }

    private Category resolveCategory(Product product) {
        Long catId = product.getCategoryId();
        if (catId == null && product.getCategory() != null) {
            catId = product.getCategory().getId();
        }
        if (catId == null) {
            return null;
        }
        Long finalCatId = catId;
        return categoryRepository.findById(finalCatId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục với id = " + finalCatId));
    }

    private Brand resolveBrand(Product product) {
        Long bId = product.getBrandId();
        if (bId == null && product.getBrand() != null) {
            bId = product.getBrand().getId();
        }
        if (bId == null) {
            return null;
        }
        Long finalBrandId = bId;
        return brandRepository.findById(finalBrandId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thương hiệu với id = " + finalBrandId));
    }
}
