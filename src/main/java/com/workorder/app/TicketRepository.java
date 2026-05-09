package com.workorder.app;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByCreatorIdOrderByUpdatedAtDesc(Long creatorId);
    List<Ticket> findByAssigneeIdOrderByUpdatedAtDesc(Long assigneeId);
    List<Ticket> findAllByOrderByUpdatedAtDesc();
    long countByStatus(TicketStatus status);
}
