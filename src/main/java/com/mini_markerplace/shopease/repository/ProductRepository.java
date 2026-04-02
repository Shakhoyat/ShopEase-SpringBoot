package com.mini_markerplace.shopease.repository;

import com.mini_markerplace.shopease.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("SELECT p FROM Product p WHERE p.id = :id")
        Optional<Product> findByIdWithLock(@Param("id") Long id);

        Page<Product> findByAvailableTrue(Pageable pageable);

        List<Product> findBySellerId(Long sellerId);

        List<Product> findBySellerUsername(String username);

        @Query("SELECT p FROM Product p WHERE p.available = true " +
                        "AND (:searchPattern IS NULL OR LOWER(p.name) LIKE :searchPattern) " +
                        "AND (:category IS NULL OR p.category = :category)")
        Page<Product> searchProducts(@Param("searchPattern") String searchPattern,
                        @Param("category") String category,
                        Pageable pageable);

        @Query("SELECT DISTINCT p.category FROM Product p WHERE p.category IS NOT NULL ORDER BY p.category")
        List<String> findAllCategories();

        long countByAvailableTrue();

        List<Product> findTop4ByAvailableTrueOrderByCreatedAtDesc();

        long countByStockLessThan(int threshold);
}
