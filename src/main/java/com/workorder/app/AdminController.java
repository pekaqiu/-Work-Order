package com.workorder.app;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AppUserRepository userRepository;
    private final AnnouncementRepository announcementRepository;

    public AdminController(AppUserRepository userRepository, AnnouncementRepository announcementRepository) {
        this.userRepository = userRepository;
        this.announcementRepository = announcementRepository;
    }

    @GetMapping
    public String page(HttpSession session, Model model) {
        AppUser currentUser = SessionUser.get(session);
        if (currentUser.getRole() != RoleType.ADMIN) {
            return "redirect:/dashboard";
        }
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("announcements", announcementRepository.findTop5ByOrderByPublishTimeDesc());
        model.addAttribute("announcementForm", new AnnouncementForm());
        return "admin";
    }

    @PostMapping("/announcements")
    public String createAnnouncement(@Valid @ModelAttribute("announcementForm") AnnouncementForm form,
                                     BindingResult bindingResult,
                                     HttpSession session,
                                     Model model,
                                     RedirectAttributes redirectAttributes) {
        AppUser currentUser = SessionUser.get(session);
        if (currentUser.getRole() != RoleType.ADMIN) {
            return "redirect:/dashboard";
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("users", userRepository.findAll());
            model.addAttribute("announcements", announcementRepository.findTop5ByOrderByPublishTimeDesc());
            return "admin";
        }
        Announcement announcement = new Announcement();
        announcement.setTitle(form.getTitle());
        announcement.setContent(form.getContent());
        announcement.setPublishTime(LocalDateTime.now());
        announcementRepository.save(announcement);
        redirectAttributes.addFlashAttribute("success", "公告已发布");
        return "redirect:/admin";
    }
}
