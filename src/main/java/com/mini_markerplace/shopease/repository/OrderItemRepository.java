package com.mini_markerplace.shopease.repository;

import com.mini_markerplace.shopease.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByProductSellerId(Long sellerId);
}
