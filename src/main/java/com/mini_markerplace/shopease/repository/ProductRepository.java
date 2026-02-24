package com.mini_markerplace.shopease.repository;

import com.mini_markerplace.shopease.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Page<Product> findByAvailableTrue(Pageable pageable);

    List<Product> findBySellerId(Long sellerId);

    List<Product> findBySellerUsername(String username);
}
