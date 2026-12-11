package com.example.productservice.dto;


import com.example.productservice.entity.*;
import java.util.*;
public final class ProductMapper {
    private ProductMapper() {}
    public static Category category(LookupRequest r) { return new Category(r.name().trim(),r.description()); }
    public static Brand brand(LookupRequest r) { return new Brand(r.name().trim(),r.description()); }
    public static LookupResponse response(Category e) { return e==null?null:new LookupResponse(e.getId(),e.getName(),e.getDescription()); }
    public static LookupResponse response(Brand e) { return e==null?null:new LookupResponse(e.getId(),e.getName(),e.getDescription()); }
    public static ProductImageResponse response(ProductImage e) { return new ProductImageResponse(e.getId(),e.getProduct().getId(),e.getImageUrl(),e.getIsPrimary()); }
    public static ProductResponse response(Product e) { return new ProductResponse(e.getId(),e.getName(),e.getPrice(),e.getQuantity(),e.getDescription(),response(e.getCategory()),response(e.getBrand()),e.getImages()==null?List.of():e.getImages().stream().map(ProductMapper::response).toList()); }
    public static Product product(ProductRequest r) {
        Product e=new Product(); e.setName(r.name()); e.setPrice(r.price()); e.setQuantity(r.quantity());
        e.setDescription(r.description()); e.setCategoryId(r.categoryId()); e.setBrandId(r.brandId());
        e.setImages(r.images()==null?null:new ArrayList<>(r.images().stream().map(i -> new ProductImage(i.imageUrl().trim(),i.isPrimary(),e)).toList()));
        return e;
    }
    public static ProductImage image(ProductImageRequest r) { ProductImage e=new ProductImage(r.imageUrl(),r.isPrimary(),null); e.setProductId(r.productId()); return e; }
}
