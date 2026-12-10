package com.campus.skill_exchange.controller;

import com.campus.skill_exchange.dto.UserProfileDto;
import com.campus.skill_exchange.entity.Feedback;
import com.campus.skill_exchange.entity.User;
import com.campus.skill_exchange.service.FeedbackService;
import com.campus.skill_exchange.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controller managing student profile view and modifications.
 */
@Controller
public class ProfileController {

    private final UserService userService;
    private final FeedbackService feedbackService;

    public ProfileController(UserService userService, FeedbackService feedbackService) {
        this.userService = userService;
        this.feedbackService = feedbackService;
    }

    @GetMapping("/profile")
    public String viewMyProfile(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        User user = userService.getByIdWithSkills(loggedInUser.getId());
        Double avgRating = userService.getAverageRating(user.getId());
        List<Feedback> reviews = feedbackService.getFeedbackForUser(user.getId());

        model.addAttribute("user", user);
        model.addAttribute("avgRating", avgRating);
        model.addAttribute("reviews", reviews);
        model.addAttribute("isSelf", true);

        return "profile/view";
    }

    @GetMapping("/profile/{id}")
    public String viewOtherProfile(@PathVariable("id") Long id, HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        User user = userService.getByIdWithSkills(id);
        Double avgRating = userService.getAverageRating(user.getId());
        List<Feedback> reviews = feedbackService.getFeedbackForUser(user.getId());

        boolean isSelf = loggedInUser != null && loggedInUser.getId().equals(user.getId());

        model.addAttribute("user", user);
        model.addAttribute("avgRating", avgRating);
        model.addAttribute("reviews", reviews);
        model.addAttribute("isSelf", isSelf);

        return "profile/view";
    }

    @GetMapping("/profile/edit")
    public String showEditProfileForm(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        User user = userService.getById(loggedInUser.getId());
        if (!model.containsAttribute("profileDto")) {
            UserProfileDto dto = new UserProfileDto(
                    user.getName(),
                    user.getDepartment(),
                    user.getYear(),
                    user.getBio()
            );
            model.addAttribute("profileDto", dto);
        }

        return "profile/edit";
    }

    @PostMapping("/profile/edit")
    public String updateProfile(@Valid @ModelAttribute("profileDto") UserProfileDto profileDto,
                                BindingResult bindingResult,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        if (bindingResult.hasErrors()) {
            return "profile/edit";
        }

        User updatedUser = userService.updateProfile(loggedInUser.getId(), profileDto);
        session.setAttribute("loggedInUser", updatedUser);
        redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully!");

        return "redirect:/profile";
    }
}
