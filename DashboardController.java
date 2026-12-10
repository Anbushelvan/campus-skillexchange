package com.campus.skill_exchange.controller;

import com.campus.skill_exchange.dto.DashboardSummaryDto;
import com.campus.skill_exchange.dto.SkillMatchDto;
import com.campus.skill_exchange.entity.ExchangeRequest;
import com.campus.skill_exchange.entity.Session;
import com.campus.skill_exchange.entity.User;
import com.campus.skill_exchange.service.ExchangeRequestService;
import com.campus.skill_exchange.service.SessionService;
import com.campus.skill_exchange.service.SkillMatchService;
import com.campus.skill_exchange.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * Controller managing the main student dashboard view.
 */
@Controller
public class DashboardController {

    private final UserService userService;
    private final SkillMatchService skillMatchService;
    private final ExchangeRequestService exchangeRequestService;
    private final SessionService sessionService;

    public DashboardController(UserService userService,
                               SkillMatchService skillMatchService,
                               ExchangeRequestService exchangeRequestService,
                               SessionService sessionService) {
        this.userService = userService;
        this.skillMatchService = skillMatchService;
        this.exchangeRequestService = exchangeRequestService;
        this.sessionService = sessionService;
    }

    @GetMapping("/")
    public String root(HttpSession session) {
        if (session.getAttribute("loggedInUser") != null) {
            return "redirect:/dashboard";
        }
        return "redirect:/login";
    }

    @GetMapping("/dashboard")
    public String showDashboard(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        // Fetch fresh state of user with skills
        DashboardSummaryDto summary = userService.getDashboardSummary(loggedInUser.getId());
        List<SkillMatchDto> topMatches = skillMatchService.findMatchesForUser(loggedInUser.getId());
        List<ExchangeRequest> pendingRequests = exchangeRequestService.getPendingReceivedRequests(loggedInUser.getId());
        List<Session> upcomingSessions = sessionService.getUpcomingSessions(loggedInUser.getId());

        model.addAttribute("summary", summary);
        model.addAttribute("currentUser", summary.getUser());
        model.addAttribute("topMatches", topMatches.size() > 3 ? topMatches.subList(0, 3) : topMatches);
        model.addAttribute("pendingRequests", pendingRequests);
        model.addAttribute("upcomingSessions", upcomingSessions);

        return "dashboard/index";
    }
}
