package com.campus.skill_exchange.controller;

import com.campus.skill_exchange.dto.ExchangeRequestDto;
import com.campus.skill_exchange.entity.ExchangeRequest;
import com.campus.skill_exchange.entity.Skill;
import com.campus.skill_exchange.entity.User;
import com.campus.skill_exchange.exception.DuplicateResourceException;
import com.campus.skill_exchange.exception.InvalidOperationException;
import com.campus.skill_exchange.service.ExchangeRequestService;
import com.campus.skill_exchange.service.SkillService;
import com.campus.skill_exchange.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Set;

/**
 * Controller handling exchange request proposals, acceptances, and rejections.
 */
@Controller
@RequestMapping("/requests")
public class ExchangeRequestController {

    private final ExchangeRequestService exchangeRequestService;
    private final UserService userService;
    private final SkillService skillService;

    public ExchangeRequestController(ExchangeRequestService exchangeRequestService,
                                     UserService userService,
                                     SkillService skillService) {
        this.exchangeRequestService = exchangeRequestService;
        this.userService = userService;
        this.skillService = skillService;
    }

    @GetMapping
    public String viewRequests(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        List<ExchangeRequest> receivedPending = exchangeRequestService.getPendingReceivedRequests(loggedInUser.getId());
        List<ExchangeRequest> sentRequests = exchangeRequestService.getSentRequests(loggedInUser.getId());
        List<ExchangeRequest> acceptedRequests = exchangeRequestService.getAcceptedRequests(loggedInUser.getId());

        model.addAttribute("receivedPending", receivedPending);
        model.addAttribute("sentRequests", sentRequests);
        model.addAttribute("acceptedRequests", acceptedRequests);

        return "requests/index";
    }

    @GetMapping("/new")
    public String showSendRequestForm(@RequestParam(value = "receiverId", required = false) Long receiverId,
                                      @RequestParam(value = "requestedSkillId", required = false) Long requestedSkillId,
                                      HttpSession session,
                                      Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        User sender = userService.getByIdWithSkills(loggedInUser.getId());

        // Sender must offer at least one skill
        if (sender.getTeachingSkills().isEmpty()) {
            model.addAttribute("errorMessage", "You must add at least one skill to your 'Skills I Can Teach' before sending an exchange proposal.");
        }

        ExchangeRequestDto dto = new ExchangeRequestDto();
        if (receiverId != null) {
            dto.setReceiverId(receiverId);
            User receiver = userService.getByIdWithSkills(receiverId);
            model.addAttribute("receiver", receiver);
            model.addAttribute("receiverTeachingSkills", receiver.getTeachingSkills());
        }

        if (requestedSkillId != null) {
            dto.setRequestedSkillId(requestedSkillId);
        }

        List<User> otherStudents = userService.getAllUsers().stream()
                .filter(u -> !u.getId().equals(sender.getId()))
                .toList();

        model.addAttribute("requestDto", dto);
        model.addAttribute("senderTeachingSkills", sender.getTeachingSkills());
        model.addAttribute("otherStudents", otherStudents);
        model.addAttribute("allSkills", skillService.getAllSkills());

        return "requests/send";
    }

    @PostMapping("/send")
    public String processSendRequest(@Valid @ModelAttribute("requestDto") ExchangeRequestDto requestDto,
                                     BindingResult bindingResult,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes,
                                     Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        if (bindingResult.hasErrors()) {
            User sender = userService.getByIdWithSkills(loggedInUser.getId());
            model.addAttribute("senderTeachingSkills", sender.getTeachingSkills());
            model.addAttribute("otherStudents", userService.getAllUsers().stream().filter(u -> !u.getId().equals(sender.getId())).toList());
            model.addAttribute("allSkills", skillService.getAllSkills());
            return "requests/send";
        }

        try {
            exchangeRequestService.sendRequest(loggedInUser.getId(), requestDto);
            redirectAttributes.addFlashAttribute("successMessage", "Skill exchange proposal sent successfully!");
            return "redirect:/requests";
        } catch (DuplicateResourceException | InvalidOperationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/requests";
        }
    }

    @PostMapping("/{id}/accept")
    public String acceptRequest(@PathVariable("id") Long id,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        try {
            exchangeRequestService.acceptRequest(id, loggedInUser.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Exchange request accepted! You can now schedule a learning session.");
        } catch (InvalidOperationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/requests";
    }

    @PostMapping("/{id}/reject")
    public String rejectRequest(@PathVariable("id") Long id,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        try {
            exchangeRequestService.rejectRequest(id, loggedInUser.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Exchange request declined.");
        } catch (InvalidOperationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/requests";
    }
}
