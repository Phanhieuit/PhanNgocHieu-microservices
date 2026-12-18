package com.example.productservice.repository;

import com.example.productservice.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id in :ids order by p.id")
    List<Product> findAllForInventoryUpdate(@Param("ids") java.util.Collection<Long> ids);
    @Query("select p from Product p where (:name is null or lower(p.name) like lower(concat('%', :name, '%'))) "
            + "and (:categoryId is null or p.category.id = :categoryId) "
            + "and (:brandId is null or p.brand.id = :brandId)")
    List<Product> search(@Param("name") String name, @Param("categoryId") Long categoryId, @Param("brandId") Long brandId);
    List<Product> findByNameContainingIgnoreCase(String name);

    List<Product> findByCategory_Id(Long categoryId);

    List<Product> findByBrand_Id(Long brandId);

    boolean existsByCategory_Id(Long categoryId);

    boolean existsByBrand_Id(Long brandId);
}
