package com.workorder.app;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {

    private final TicketRepository ticketRepository;
    private final AnnouncementRepository announcementRepository;
    private final TicketService ticketService;

    public DashboardController(TicketRepository ticketRepository,
                               AnnouncementRepository announcementRepository,
                               TicketService ticketService) {
        this.ticketRepository = ticketRepository;
        this.announcementRepository = announcementRepository;
        this.ticketService = ticketService;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        AppUser currentUser = SessionUser.get(session);
        List<Ticket> visibleTickets = ticketService.findVisibleTickets(currentUser);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("recentTickets", visibleTickets.stream().limit(6).toList());
        model.addAttribute("announcements", announcementRepository.findTop5ByOrderByPublishTimeDesc());
        model.addAttribute("createdCount", ticketRepository.countByStatus(TicketStatus.CREATED));
        model.addAttribute("processingCount", ticketRepository.countByStatus(TicketStatus.PROCESSING));
        model.addAttribute("resolvedCount", ticketRepository.countByStatus(TicketStatus.RESOLVED));
        model.addAttribute("closedCount", ticketRepository.countByStatus(TicketStatus.CLOSED));
        return "dashboard";
    }
}
