package com.campus.skill_exchange.service;

import com.campus.skill_exchange.dto.FeedbackDto;
import com.campus.skill_exchange.entity.Feedback;
import java.util.List;

/**
 * Service interface for peer feedback and star ratings.
 */
public interface FeedbackService {

    Feedback submitFeedback(Long giverId, FeedbackDto dto);

    List<Feedback> getFeedbackForUser(Long userId);

    Double getAverageRatingForUser(Long userId);

    boolean hasGivenFeedback(Long sessionId, Long giverId);
}
