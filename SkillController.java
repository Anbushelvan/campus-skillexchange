package com.campus.skill_exchange.controller;

import com.campus.skill_exchange.entity.Skill;
import com.campus.skill_exchange.entity.User;
import com.campus.skill_exchange.exception.DuplicateResourceException;
import com.campus.skill_exchange.service.SkillService;
import com.campus.skill_exchange.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controller managing student skill catalog and teaching/learning selections.
 */
@Controller
@RequestMapping("/skills")
public class SkillController {

    private final SkillService skillService;
    private final UserService userService;

    public SkillController(SkillService skillService, UserService userService) {
        this.skillService = skillService;
        this.userService = userService;
    }

    @GetMapping
    public String showSkillsManagement(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        User user = userService.getByIdWithSkills(loggedInUser.getId());
        List<Skill> allSkills = skillService.getAllSkills();

        model.addAttribute("user", user);
        model.addAttribute("teachingSkills", user.getTeachingSkills());
        model.addAttribute("learningSkills", user.getLearningSkills());
        model.addAttribute("allSkills", allSkills);

        return "skills/manage";
    }

    @PostMapping("/teach/add")
    public String addTeachingSkill(@RequestParam("skillId") Long skillId,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        try {
            skillService.addTeachingSkill(loggedInUser.getId(), skillId);
            redirectAttributes.addFlashAttribute("successMessage", "Skill added to your teaching list!");
        } catch (DuplicateResourceException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/skills";
    }

    @PostMapping("/teach/remove")
    public String removeTeachingSkill(@RequestParam("skillId") Long skillId,
                                      HttpSession session,
                                      RedirectAttributes redirectAttributes) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        skillService.removeTeachingSkill(loggedInUser.getId(), skillId);
        redirectAttributes.addFlashAttribute("successMessage", "Teaching skill removed.");
        return "redirect:/skills";
    }

    @PostMapping("/learn/add")
    public String addLearningSkill(@RequestParam("skillId") Long skillId,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        try {
            skillService.addLearningSkill(loggedInUser.getId(), skillId);
            redirectAttributes.addFlashAttribute("successMessage", "Skill added to your learning goals!");
        } catch (DuplicateResourceException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/skills";
    }

    @PostMapping("/learn/remove")
    public String removeLearningSkill(@RequestParam("skillId") Long skillId,
                                      HttpSession session,
                                      RedirectAttributes redirectAttributes) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        skillService.removeLearningSkill(loggedInUser.getId(), skillId);
        redirectAttributes.addFlashAttribute("successMessage", "Learning goal removed.");
        return "redirect:/skills";
    }
}
