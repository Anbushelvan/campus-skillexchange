package com.campus.skill_exchange.controller;

import com.campus.skill_exchange.dto.SkillMatchDto;
import com.campus.skill_exchange.entity.Skill;
import com.campus.skill_exchange.entity.User;
import com.campus.skill_exchange.repository.UserRepository;
import com.campus.skill_exchange.service.FeedbackService;
import com.campus.skill_exchange.service.SkillMatchService;
import com.campus.skill_exchange.service.SkillService;
import com.campus.skill_exchange.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.*;

/**
 * Controller handling Skill Search and Skill Matching exploration.
 */
@Controller
public class SearchController {

    private final UserRepository userRepository;
    private final UserService userService;
    private final SkillService skillService;
    private final SkillMatchService skillMatchService;
    private final FeedbackService feedbackService;

    public SearchController(UserRepository userRepository,
                            UserService userService,
                            SkillService skillService,
                            SkillMatchService skillMatchService,
                            FeedbackService feedbackService) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.skillService = skillService;
        this.skillMatchService = skillMatchService;
        this.feedbackService = feedbackService;
    }

    @GetMapping("/search")
    public String searchSkills(@RequestParam(value = "q", required = false) String query,
                               HttpSession session,
                               Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        Long currentUserId = loggedInUser != null ? loggedInUser.getId() : -1L;

        List<User> results;
        if (query != null && !query.trim().isEmpty()) {
            results = userRepository.searchStudentsForSkill(query.trim(), currentUserId);
        } else {
            // If no search query yet, list other students
            results = userRepository.findAll().stream()
                    .filter(u -> !u.getId().equals(currentUserId))
                    .toList();
        }

        // Map student IDs to their computed average ratings
        Map<Long, Double> ratingsMap = new HashMap<>();
        for (User student : results) {
            ratingsMap.put(student.getId(), userService.getAverageRating(student.getId()));
        }

        List<Skill> allSkills = skillService.getAllSkills();

        model.addAttribute("query", query != null ? query.trim() : "");
        model.addAttribute("students", results);
        model.addAttribute("ratingsMap", ratingsMap);
        model.addAttribute("allSkills", allSkills);

        return "search/index";
    }

    @GetMapping("/matches")
    public String showMatches(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        List<SkillMatchDto> matches = skillMatchService.findMatchesForUser(loggedInUser.getId());
        User currentUser = userService.getByIdWithSkills(loggedInUser.getId());

        long mutualCount = matches.stream().filter(SkillMatchDto::isMutual).count();

        model.addAttribute("matches", matches);
        model.addAttribute("mutualCount", mutualCount);
        model.addAttribute("currentUser", currentUser);

        return "matches/index";
    }
}
