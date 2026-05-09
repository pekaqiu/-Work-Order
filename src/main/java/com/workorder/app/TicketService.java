package com.workorder.app;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class TicketService {

    private static final DateTimeFormatter CODE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final TicketRepository ticketRepository;
    private final TicketCategoryRepository categoryRepository;
    private final AppUserRepository userRepository;
    private final TicketLogRepository logRepository;

    public TicketService(TicketRepository ticketRepository,
                         TicketCategoryRepository categoryRepository,
                         AppUserRepository userRepository,
                         TicketLogRepository logRepository) {
        this.ticketRepository = ticketRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.logRepository = logRepository;
    }

    public List<Ticket> findVisibleTickets(AppUser currentUser) {
        return switch (currentUser.getRole()) {
            case USER -> ticketRepository.findByCreatorIdOrderByUpdatedAtDesc(currentUser.getId());
            case ENGINEER -> ticketRepository.findByAssigneeIdOrderByUpdatedAtDesc(currentUser.getId());
            case ADMIN -> ticketRepository.findAllByOrderByUpdatedAtDesc();
        };
    }

    @Transactional
    public Ticket createTicket(TicketForm form, AppUser creator) {
        Ticket ticket = new Ticket();
        LocalDateTime now = LocalDateTime.now();
        ticket.setCode("WO" + CODE_FORMATTER.format(now));
        ticket.setTitle(form.getTitle());
        ticket.setDescription(form.getDescription());
        ticket.setPriority(form.getPriority());
        ticket.setStatus(TicketStatus.CREATED);
        ticket.setCategory(categoryRepository.findById(form.getCategoryId()).orElseThrow());
        ticket.setCreator(creator);
        ticket.setCreatedAt(now);
        ticket.setUpdatedAt(now);
        ticketRepository.save(ticket);

        TicketLog log = new TicketLog();
        log.setTicket(ticket);
        log.setOperator(creator);
        log.setContent("提交工单：" + form.getDescription());
        log.setStatusAfter(TicketStatus.CREATED);
        log.setCreatedAt(now);
        logRepository.save(log);
        return ticket;
    }

    @Transactional
    public void updateTicket(Long ticketId, TicketUpdateForm form, AppUser currentUser) {
        Ticket ticket = ticketRepository.findById(ticketId).orElseThrow();
        if (form.getAssigneeId() != null) {
            ticket.setAssignee(userRepository.findById(form.getAssigneeId()).orElseThrow());
            if (ticket.getStatus() == TicketStatus.CREATED) {
                ticket.setStatus(TicketStatus.ASSIGNED);
            }
        }
        if (form.getStatus() != null) {
            ticket.setStatus(form.getStatus());
        }
        ticket.setUpdatedAt(LocalDateTime.now());
        ticketRepository.save(ticket);

        TicketLog log = new TicketLog();
        log.setTicket(ticket);
        log.setOperator(currentUser);
        log.setContent(form.getContent());
        log.setStatusAfter(ticket.getStatus());
        log.setCreatedAt(LocalDateTime.now());
        logRepository.save(log);
    }
}
