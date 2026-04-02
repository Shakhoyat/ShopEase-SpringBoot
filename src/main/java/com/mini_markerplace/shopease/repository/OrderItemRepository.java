package com.mini_markerplace.shopease.repository;

import com.mini_markerplace.shopease.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    // JOIN FETCH eliminates N+1 risk when computing seller stats (P2-10)
    @Query("SELECT oi FROM OrderItem oi JOIN FETCH oi.order o JOIN FETCH oi.product p WHERE p.seller.id = :sellerId")
    List<OrderItem> findByProductSellerId(@Param("sellerId") Long sellerId);
}
