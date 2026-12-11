package com.example.productservice.service;

import com.example.productservice.entity.Product;
import com.example.productservice.entity.ProductImage;
import com.example.productservice.exception.ResourceNotFoundException;
import com.example.productservice.repository.ProductImageRepository;
import com.example.productservice.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class ProductImageService {

    private final ProductImageRepository productImageRepository;
    private final ProductRepository productRepository;

    public ProductImageService(ProductImageRepository productImageRepository, ProductRepository productRepository) {
        this.productImageRepository = productImageRepository;
        this.productRepository = productRepository;
    }

    public List<ProductImage> getAll(Long productId) {
        if (productId != null) {
            return productImageRepository.findByProduct_Id(productId);
        }
        return productImageRepository.findAll();
    }

    public ProductImage getById(Long id) {
        return productImageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hình ảnh sản phẩm với id = " + id));
    }

    @Transactional
    public ProductImage create(ProductImage image) {
        Product product = resolveProduct(image);
        image.setId(null);
        image.setImageUrl(image.getImageUrl().trim());
        image.setProduct(product);
        if (image.getIsPrimary() == null) {
            image.setIsPrimary(false);
        }
        return productImageRepository.save(image);
    }

    @Transactional
    public ProductImage update(Long id, ProductImage payload) {
        ProductImage existing = getById(id);
        existing.setImageUrl(payload.getImageUrl().trim());
        if (payload.getIsPrimary() != null) {
            existing.setIsPrimary(payload.getIsPrimary());
        }
        if (payload.getProductId() != null || (payload.getProduct() != null && payload.getProduct().getId() != null)) {
            Product requested = resolveProduct(payload);
            if (!Objects.equals(existing.getProduct().getId(), requested.getId())) {
                throw new IllegalArgumentException("Không được chuyển ảnh sang sản phẩm khác; hãy xóa rồi tạo ảnh mới");
            }
        }
        return productImageRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        ProductImage existing = getById(id);
        Product product = existing.getProduct();
        if (product != null) {
            product.getImages().removeIf(img -> Objects.equals(img.getId(), id));
            productRepository.save(product);
        } else {
            productImageRepository.delete(existing);
        }
    }

    private Product resolveProduct(ProductImage image) {
        Long productId = image.getProductId();
        if (productId == null && image.getProduct() != null) {
            productId = image.getProduct().getId();
        }
        if (productId == null) {
            throw new IllegalArgumentException("productId không được để trống");
        }
        Long finalProductId = productId;
        return productRepository.findById(finalProductId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với id = " + finalProductId));
    }
}
