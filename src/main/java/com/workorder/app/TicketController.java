package com.workorder.app;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tickets")
public class TicketController {

    private final TicketService ticketService;
    private final TicketRepository ticketRepository;
    private final TicketCategoryRepository categoryRepository;
    private final TicketLogRepository ticketLogRepository;
    private final AppUserRepository userRepository;

    public TicketController(TicketService ticketService,
                            TicketRepository ticketRepository,
                            TicketCategoryRepository categoryRepository,
                            TicketLogRepository ticketLogRepository,
                            AppUserRepository userRepository) {
        this.ticketService = ticketService;
        this.ticketRepository = ticketRepository;
        this.categoryRepository = categoryRepository;
        this.ticketLogRepository = ticketLogRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String list(HttpSession session, Model model) {
        AppUser currentUser = SessionUser.get(session);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("tickets", ticketService.findVisibleTickets(currentUser));
        return "tickets";
    }

    @GetMapping("/new")
    public String createPage(HttpSession session, Model model) {
        model.addAttribute("currentUser", SessionUser.get(session));
        model.addAttribute("ticketForm", new TicketForm());
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("priorities", TicketPriority.values());
        return "ticket-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("ticketForm") TicketForm form,
                         BindingResult bindingResult,
                         HttpSession session,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("currentUser", SessionUser.get(session));
            model.addAttribute("categories", categoryRepository.findAll());
            model.addAttribute("priorities", TicketPriority.values());
            return "ticket-form";
        }
        Ticket ticket = ticketService.createTicket(form, SessionUser.get(session));
        redirectAttributes.addFlashAttribute("success", "工单已提交，编号为 " + ticket.getCode());
        return "redirect:/tickets";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, HttpSession session, Model model) {
        AppUser currentUser = SessionUser.get(session);
        Ticket ticket = ticketRepository.findById(id).orElseThrow();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("ticket", ticket);
        model.addAttribute("logs", ticketLogRepository.findByTicketIdOrderByCreatedAtAsc(id));
        model.addAttribute("engineers", userRepository.findByRole(RoleType.ENGINEER));
        model.addAttribute("statuses", TicketStatus.values());
        model.addAttribute("ticketUpdateForm", new TicketUpdateForm());
        return "ticket-detail";
    }

    @PostMapping("/{id}/update")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("ticketUpdateForm") TicketUpdateForm form,
                         BindingResult bindingResult,
                         HttpSession session,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            AppUser currentUser = SessionUser.get(session);
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("ticket", ticketRepository.findById(id).orElseThrow());
            model.addAttribute("logs", ticketLogRepository.findByTicketIdOrderByCreatedAtAsc(id));
            model.addAttribute("engineers", userRepository.findByRole(RoleType.ENGINEER));
            model.addAttribute("statuses", TicketStatus.values());
            return "ticket-detail";
        }
        ticketService.updateTicket(id, form, SessionUser.get(session));
        redirectAttributes.addFlashAttribute("success", "工单状态已更新");
        return "redirect:/tickets/" + id;
    }
}
