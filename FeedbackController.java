package com.campus.skill_exchange.controller;

import com.campus.skill_exchange.dto.FeedbackDto;
import com.campus.skill_exchange.entity.Session;
import com.campus.skill_exchange.entity.User;
import com.campus.skill_exchange.entity.enums.SessionStatus;
import com.campus.skill_exchange.exception.DuplicateResourceException;
import com.campus.skill_exchange.exception.InvalidOperationException;
import com.campus.skill_exchange.service.FeedbackService;
import com.campus.skill_exchange.service.SessionService;
import com.campus.skill_exchange.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Objects;

/**
 * Controller handling post-session peer reviews and 5-star ratings.
 */
@Controller
@RequestMapping("/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final SessionService sessionService;
    private final UserService userService;

    public FeedbackController(FeedbackService feedbackService,
                              SessionService sessionService,
                              UserService userService) {
        this.feedbackService = feedbackService;
        this.sessionService = sessionService;
        this.userService = userService;
    }

    @GetMapping("/new/{sessionId}")
    public String showFeedbackForm(@PathVariable("sessionId") Long sessionId,
                                   HttpSession session,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        Session learningSession = sessionService.getById(sessionId);

        if (learningSession.getStatus() != SessionStatus.COMPLETED) {
            redirectAttributes.addFlashAttribute("errorMessage", "Feedback can only be submitted for completed sessions.");
            return "redirect:/sessions";
        }

        if (feedbackService.hasGivenFeedback(sessionId, loggedInUser.getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "You have already submitted feedback for this session.");
            return "redirect:/sessions";
        }

        Long senderId = learningSession.getExchangeRequest().getSender().getId();
        Long receiverId = learningSession.getExchangeRequest().getReceiver().getId();

        Long partnerId = Objects.equals(loggedInUser.getId(), senderId) ? receiverId : senderId;
        User partner = userService.getById(partnerId);

        FeedbackDto feedbackDto = new FeedbackDto();
        feedbackDto.setSessionId(sessionId);
        feedbackDto.setReceiverId(partnerId);
        feedbackDto.setRating(5); // Default to 5 stars

        model.addAttribute("learningSession", learningSession);
        model.addAttribute("partner", partner);
        model.addAttribute("feedbackDto", feedbackDto);

        return "feedback/form";
    }

    @PostMapping("/submit")
    public String processFeedback(@Valid @ModelAttribute("feedbackDto") FeedbackDto feedbackDto,
                                  BindingResult bindingResult,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes,
                                  Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        if (bindingResult.hasErrors()) {
            Session learningSession = sessionService.getById(feedbackDto.getSessionId());
            User partner = userService.getById(feedbackDto.getReceiverId());
            model.addAttribute("learningSession", learningSession);
            model.addAttribute("partner", partner);
            return "feedback/form";
        }

        try {
            feedbackService.submitFeedback(loggedInUser.getId(), feedbackDto);
            redirectAttributes.addFlashAttribute("successMessage", "Thank you! Your feedback has been recorded.");
            return "redirect:/profile/" + feedbackDto.getReceiverId();
        } catch (DuplicateResourceException | InvalidOperationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/sessions";
        }
    }
}
