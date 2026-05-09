package com.workorder.app;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(AppUserRepository userRepository,
                               TicketCategoryRepository categoryRepository,
                               TicketRepository ticketRepository,
                               TicketLogRepository ticketLogRepository,
                               AnnouncementRepository announcementRepository) {
        return args -> {
            if (userRepository.count() > 0) {
                return;
            }

            AppUser admin = createUser("admin", "123456", "系统管理员", RoleType.ADMIN, "信息中心", "13800000001", userRepository);
            AppUser engineer = createUser("engineer", "123456", "李运维", RoleType.ENGINEER, "网络运维组", "13800000002", userRepository);
            AppUser user = createUser("zhangsan", "123456", "张三", RoleType.USER, "教务处", "13800000003", userRepository);

            TicketCategory network = createCategory("网络故障", "校园网、交换机、网络连接异常", categoryRepository);
            TicketCategory server = createCategory("服务器维护", "服务不可用、接口报错、资源异常", categoryRepository);
            TicketCategory desktop = createCategory("终端报修", "电脑、打印机、办公终端故障", categoryRepository);

            Announcement announcement = new Announcement();
            announcement.setTitle("系统使用提醒");
            announcement.setContent("提交工单时请尽量描述故障现象、发生时间和影响范围，以便更快定位问题。");
            announcement.setPublishTime(LocalDateTime.now().minusDays(1));
            announcementRepository.save(announcement);

            Ticket ticket = new Ticket();
            ticket.setCode("WO202605080001");
            ticket.setTitle("办公区网络间歇性掉线");
            ticket.setDescription("三楼办公区从上午开始出现断网，影响邮件和业务系统访问。");
            ticket.setPriority(TicketPriority.HIGH);
            ticket.setStatus(TicketStatus.PROCESSING);
            ticket.setCategory(network);
            ticket.setCreator(user);
            ticket.setAssignee(engineer);
            ticket.setCreatedAt(LocalDateTime.now().minusHours(8));
            ticket.setUpdatedAt(LocalDateTime.now().minusHours(2));
            ticketRepository.save(ticket);

            TicketLog log1 = new TicketLog();
            log1.setTicket(ticket);
            log1.setOperator(user);
            log1.setContent("提交工单并说明影响范围。");
            log1.setStatusAfter(TicketStatus.CREATED);
            log1.setCreatedAt(LocalDateTime.now().minusHours(8));
            ticketLogRepository.save(log1);

            TicketLog log2 = new TicketLog();
            log2.setTicket(ticket);
            log2.setOperator(admin);
            log2.setContent("已分派至网络运维组处理。");
            log2.setStatusAfter(TicketStatus.ASSIGNED);
            log2.setCreatedAt(LocalDateTime.now().minusHours(7));
            ticketLogRepository.save(log2);

            TicketLog log3 = new TicketLog();
            log3.setTicket(ticket);
            log3.setOperator(engineer);
            log3.setContent("已完成交换机端口排查，正在观察链路稳定性。");
            log3.setStatusAfter(TicketStatus.PROCESSING);
            log3.setCreatedAt(LocalDateTime.now().minusHours(2));
            ticketLogRepository.save(log3);
        };
    }

    private AppUser createUser(String username, String password, String realName, RoleType role, String department,
                               String phone, AppUserRepository repository) {
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPassword(password);
        user.setRealName(realName);
        user.setRole(role);
        user.setDepartment(department);
        user.setPhone(phone);
        return repository.save(user);
    }

    private TicketCategory createCategory(String name, String description, TicketCategoryRepository repository) {
        TicketCategory category = new TicketCategory();
        category.setName(name);
        category.setDescription(description);
        return repository.save(category);
    }
}
