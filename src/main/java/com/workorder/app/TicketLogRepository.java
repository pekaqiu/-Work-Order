package com.workorder.app;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketLogRepository extends JpaRepository<TicketLog, Long> {
    List<TicketLog> findByTicketIdOrderByCreatedAtAsc(Long ticketId);
}
