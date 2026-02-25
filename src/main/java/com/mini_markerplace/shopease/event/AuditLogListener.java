package com.mini_markerplace.shopease.event;

import com.mini_markerplace.shopease.entity.AuditLog;
import com.mini_markerplace.shopease.entity.Order;
import com.mini_markerplace.shopease.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Observer that persists an audit trail entry when an order is placed.
 * Subscribes to {@link OrderPlacedEvent} via Spring's event mechanism —
 * completely decoupled from {@code OrderService}.
 *
 * <p>
 * Each event results in both a log statement (for real-time monitoring)
 * and a database record (for persistent audit trail queryable by admins).
 * </p>
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditLogListener {

    private final AuditLogRepository auditLogRepository;

    @EventListener
    @Transactional
    public void onOrderPlaced(OrderPlacedEvent event) {
        Order order = event.getOrder();
        String buyer = order.getBuyer().getUsername();
        String details = String.format(
                "Order #%d | Total: $%s | Items: %d",
                order.getId(),
                order.getTotalAmount().toPlainString(),
                order.getItems().size());

        // Persist to audit_logs table
        AuditLog entry = new AuditLog("ORDER_PLACED", buyer, details);
        auditLogRepository.save(entry);

        // Also log for real-time monitoring
        log.info("AUDIT — {}: {}", entry.getAction(), details);
    }
}
