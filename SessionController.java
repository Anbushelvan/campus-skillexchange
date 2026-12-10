package com.campus.skill_exchange.controller;

import com.campus.skill_exchange.dto.SessionScheduleDto;
import com.campus.skill_exchange.entity.ExchangeRequest;
import com.campus.skill_exchange.entity.Session;
import com.campus.skill_exchange.entity.Skill;
import com.campus.skill_exchange.entity.User;
import com.campus.skill_exchange.entity.enums.MeetingType;
import com.campus.skill_exchange.exception.InvalidOperationException;
import com.campus.skill_exchange.service.ExchangeRequestService;
import com.campus.skill_exchange.service.FeedbackService;
import com.campus.skill_exchange.service.SessionService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller handling session scheduling, status tracking, and completions.
 */
@Controller
@RequestMapping("/sessions")
public class SessionController {

    private final SessionService sessionService;
    private final ExchangeRequestService exchangeRequestService;
    private final FeedbackService feedbackService;

    public SessionController(SessionService sessionService,
                             ExchangeRequestService exchangeRequestService,
                             FeedbackService feedbackService) {
        this.sessionService = sessionService;
        this.exchangeRequestService = exchangeRequestService;
        this.feedbackService = feedbackService;
    }

    @GetMapping
    public String viewSessions(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        List<Session> upcoming = sessionService.getUpcomingSessions(loggedInUser.getId());
        List<Session> completed = sessionService.getCompletedSessions(loggedInUser.getId());

        // Track whether logged in user has already provided feedback for completed sessions
        Map<Long, Boolean> feedbackGivenMap = new HashMap<>();
        for (Session s : completed) {
            feedbackGivenMap.put(s.getId(), feedbackService.hasGivenFeedback(s.getId(), loggedInUser.getId()));
        }

        model.addAttribute("upcomingSessions", upcoming);
        model.addAttribute("completedSessions", completed);
        model.addAttribute("feedbackGivenMap", feedbackGivenMap);
        model.addAttribute("currentUserId", loggedInUser.getId());

        return "sessions/index";
    }

    @GetMapping("/schedule/{requestId}")
    public String showScheduleForm(@PathVariable("requestId") Long requestId,
                                   HttpSession session,
                                   Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        ExchangeRequest request = exchangeRequestService.getById(requestId);

        SessionScheduleDto scheduleDto = new SessionScheduleDto();
        scheduleDto.setRequestId(requestId);
        scheduleDto.setSessionDate(LocalDate.now().plusDays(1));
        scheduleDto.setSessionTime("15:00");
        scheduleDto.setMeetingType(MeetingType.ONLINE);

        List<Skill> availableSkills = new ArrayList<>();
        availableSkills.add(request.getRequestedSkill());
        if (!request.getRequestedSkill().getId().equals(request.getOfferedSkill().getId())) {
            availableSkills.add(request.getOfferedSkill());
        }

        model.addAttribute("exchangeRequest", request);
        model.addAttribute("scheduleDto", scheduleDto);
        model.addAttribute("availableSkills", availableSkills);
        model.addAttribute("meetingTypes", MeetingType.values());

        return "sessions/schedule";
    }

    @PostMapping("/schedule")
    public String processScheduleSession(@Valid @ModelAttribute("scheduleDto") SessionScheduleDto scheduleDto,
                                         BindingResult bindingResult,
                                         HttpSession session,
                                         RedirectAttributes redirectAttributes,
                                         Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        if (bindingResult.hasErrors()) {
            ExchangeRequest request = exchangeRequestService.getById(scheduleDto.getRequestId());
            List<Skill> availableSkills = new ArrayList<>();
            availableSkills.add(request.getRequestedSkill());
            if (!request.getRequestedSkill().getId().equals(request.getOfferedSkill().getId())) {
                availableSkills.add(request.getOfferedSkill());
            }
            model.addAttribute("exchangeRequest", request);
            model.addAttribute("availableSkills", availableSkills);
            model.addAttribute("meetingTypes", MeetingType.values());
            return "sessions/schedule";
        }

        try {
            sessionService.scheduleSession(loggedInUser.getId(), scheduleDto);
            redirectAttributes.addFlashAttribute("successMessage", "Learning session scheduled successfully!");
            return "redirect:/sessions";
        } catch (InvalidOperationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/sessions";
        }
    }

    @PostMapping("/{id}/complete")
    public String completeSession(@PathVariable("id") Long id,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        try {
            sessionService.completeSession(id, loggedInUser.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Session marked as completed! Please share your feedback.");
            return "redirect:/feedback/new/" + id;
        } catch (InvalidOperationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/sessions";
        }
    }

    @PostMapping("/{id}/cancel")
    public String cancelSession(@PathVariable("id") Long id,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        try {
            sessionService.cancelSession(id, loggedInUser.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Session has been cancelled.");
        } catch (InvalidOperationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/sessions";
    }
}
