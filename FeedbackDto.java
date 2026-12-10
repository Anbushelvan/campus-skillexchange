package com.campus.skill_exchange.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO for submitting rating and review after session completion.
 */
public class FeedbackDto {

    @NotNull(message = "Session ID is required")
    private Long sessionId;

    @NotNull(message = "Receiver ID is required")
    private Long receiverId;

    @NotNull(message = "Rating from 1 to 5 is required")
    @Min(value = 1, message = "Rating must be at least 1 star")
    @Max(value = 5, message = "Rating cannot exceed 5 stars")
    private Integer rating;

    @Size(max = 1000, message = "Feedback comment cannot exceed 1000 characters")
    private String comment;

    public FeedbackDto() {
    }

    public FeedbackDto(Long sessionId, Long receiverId, Integer rating, String comment) {
        this.sessionId = sessionId;
        this.receiverId = receiverId;
        this.rating = rating;
        this.comment = comment;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public Long getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(Long receiverId) {
        this.receiverId = receiverId;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
