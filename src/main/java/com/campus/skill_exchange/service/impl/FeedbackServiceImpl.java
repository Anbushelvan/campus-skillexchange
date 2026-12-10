package com.campus.skill_exchange.service.impl;

import com.campus.skill_exchange.dto.FeedbackDto;
import com.campus.skill_exchange.entity.Feedback;
import com.campus.skill_exchange.entity.Session;
import com.campus.skill_exchange.entity.User;
import com.campus.skill_exchange.entity.enums.SessionStatus;
import com.campus.skill_exchange.exception.DuplicateResourceException;
import com.campus.skill_exchange.exception.InvalidOperationException;
import com.campus.skill_exchange.exception.ResourceNotFoundException;
import com.campus.skill_exchange.repository.FeedbackRepository;
import com.campus.skill_exchange.repository.SessionRepository;
import com.campus.skill_exchange.repository.UserRepository;
import com.campus.skill_exchange.service.FeedbackService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * Implementation of FeedbackService managing ratings and reviews.
 */
@Service
@Transactional
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;

    public FeedbackServiceImpl(FeedbackRepository feedbackRepository,
                               SessionRepository sessionRepository,
                               UserRepository userRepository) {
        this.feedbackRepository = feedbackRepository;
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Feedback submitFeedback(Long giverId, FeedbackDto dto) {
        Session session = sessionRepository.findById(dto.getSessionId())
                .orElseThrow(() -> new ResourceNotFoundException("Session not found with ID: " + dto.getSessionId()));

        if (session.getStatus() != SessionStatus.COMPLETED) {
            throw new InvalidOperationException("Feedback can only be submitted for completed sessions.");
        }

        Long senderId = session.getExchangeRequest().getSender().getId();
        Long receiverId = session.getExchangeRequest().getReceiver().getId();

        if (!Objects.equals(giverId, senderId) && !Objects.equals(giverId, receiverId)) {
            throw new InvalidOperationException("You were not a participant in this learning session.");
        }

        // Determine recipient of feedback (the other participant)
        Long targetStudentId = Objects.equals(giverId, senderId) ? receiverId : senderId;

        // Prevent duplicate feedback
        if (feedbackRepository.existsBySessionIdAndGiverId(session.getId(), giverId)) {
            throw new DuplicateResourceException("You have already submitted feedback for this session.");
        }

        User giver = userRepository.findById(giverId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + giverId));
        User receiver = userRepository.findById(targetStudentId)
                .orElseThrow(() -> new ResourceNotFoundException("Target user not found with ID: " + targetStudentId));

        Feedback feedback = new Feedback(
                session,
                giver,
                receiver,
                dto.getRating(),
                dto.getComment() != null ? dto.getComment().trim() : ""
        );

        return feedbackRepository.save(feedback);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Feedback> getFeedbackForUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        return feedbackRepository.findByReceiverOrderByCreatedAtDesc(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Double getAverageRatingForUser(Long userId) {
        Double avg = feedbackRepository.calculateAverageRatingForUser(userId);
        if (avg == null) {
            return 0.0;
        }
        return Math.round(avg * 10.0) / 10.0;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasGivenFeedback(Long sessionId, Long giverId) {
        return feedbackRepository.existsBySessionIdAndGiverId(sessionId, giverId);
    }
}
