package com.libwill.ventas.repository;

import com.libwill.ventas.entity.OutboxEvent;
import com.libwill.ventas.entity.OutboxStatus;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {
    List<OutboxEvent> findByStatusOrderByCreatedAtAsc(OutboxStatus status);
    long countByStatus(OutboxStatus status);
    Page<OutboxEvent> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
