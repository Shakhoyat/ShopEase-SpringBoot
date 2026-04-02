package com.mini_markerplace.shopease.repository;

import com.mini_markerplace.shopease.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findAllByOrderByCreatedAtDesc();

    List<AuditLog> findByActionOrderByCreatedAtDesc(String action);

    List<AuditLog> findTop10ByOrderByCreatedAtDesc();
}
