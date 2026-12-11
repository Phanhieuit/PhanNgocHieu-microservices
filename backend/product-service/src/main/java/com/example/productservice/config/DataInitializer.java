package com.example.productservice.config;

import com.example.productservice.entity.Brand;
import com.example.productservice.entity.Category;
import com.example.productservice.entity.Product;
import com.example.productservice.repository.BrandRepository;
import com.example.productservice.repository.CategoryRepository;
import com.example.productservice.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@ConditionalOnProperty(name = "app.seed-data", havingValue = "true")
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ProductRepository productRepository;

    public DataInitializer(
            CategoryRepository categoryRepository,
            BrandRepository brandRepository,
            ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0 || brandRepository.count() > 0 || productRepository.count() > 0) {
            return;
        }

        Category peripherals = categoryRepository.save(new Category("Phụ kiện máy tính", "Chuột, bàn phím, webcam, tai nghe"));
        Category displays = categoryRepository.save(new Category("Màn hình & Lưu trữ", "Màn hình máy tính và ổ cứng"));

        Brand logitech = brandRepository.save(new Brand("Logitech", "Thiết bị ngoại vi máy tính"));
        Brand dell = brandRepository.save(new Brand("Dell", "Màn hình và phụ kiện văn phòng"));
        Brand samsung = brandRepository.save(new Brand("Samsung", "Thiết bị lưu trữ và màn hình"));

        productRepository.saveAll(List.of(
                new Product("Mouse", new BigDecimal("150000"), 50, "Chuột văn phòng không dây", peripherals, logitech),
                new Product("Keyboard", new BigDecimal("250000"), 35, "Bàn phím cơ nhỏ gọn", peripherals, logitech),
                new Product("Monitor", new BigDecimal("2500000"), 20, "Màn hình Full HD 24 inch", displays, dell),
                new Product("Laptop Stand", new BigDecimal("320000"), 40, "Giá đỡ laptop hợp kim nhôm", peripherals, dell),
                new Product("USB-C Hub", new BigDecimal("450000"), 30, "Bộ chuyển đổi đa năng USB-C", peripherals, dell),
                new Product("Webcam HD", new BigDecimal("680000"), 25, "Webcam 1080p tích hợp micro", peripherals, logitech),
                new Product("Headset Gaming", new BigDecimal("890000"), 18, "Tai nghe chụp tai có mic", peripherals, logitech),
                new Product("Mouse Pad XL", new BigDecimal("120000"), 60, "Lót chuột cỡ lớn chống trượt", peripherals, logitech),
                new Product("External SSD 1TB", new BigDecimal("2150000"), 15, "Ổ cứng di động SSD 1TB USB 3.2", displays, samsung),
                new Product("Mechanical Switches", new BigDecimal("350000"), 100, "Bộ switch bàn phím cơ 35 cái", peripherals, logitech)
        ));
    }
}
