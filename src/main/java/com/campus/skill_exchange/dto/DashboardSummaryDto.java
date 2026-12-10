package com.campus.skill_exchange.dto;

import com.campus.skill_exchange.entity.User;

/**
 * DTO carrying aggregated metrics for the user's dashboard.
 */
public class DashboardSummaryDto {

    private User user;
    private int teachingSkillsCount;
    private int learningSkillsCount;
    private int skillMatchesCount;
    private int pendingRequestsCount;
    private int upcomingSessionsCount;
    private int completedSessionsCount;
    private Double averageRating;

    public DashboardSummaryDto() {
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public int getTeachingSkillsCount() {
        return teachingSkillsCount;
    }

    public void setTeachingSkillsCount(int teachingSkillsCount) {
        this.teachingSkillsCount = teachingSkillsCount;
    }

    public int getLearningSkillsCount() {
        return learningSkillsCount;
    }

    public void setLearningSkillsCount(int learningSkillsCount) {
        this.learningSkillsCount = learningSkillsCount;
    }

    public int getSkillMatchesCount() {
        return skillMatchesCount;
    }

    public void setSkillMatchesCount(int skillMatchesCount) {
        this.skillMatchesCount = skillMatchesCount;
    }

    public int getPendingRequestsCount() {
        return pendingRequestsCount;
    }

    public void setPendingRequestsCount(int pendingRequestsCount) {
        this.pendingRequestsCount = pendingRequestsCount;
    }

    public int getUpcomingSessionsCount() {
        return upcomingSessionsCount;
    }

    public void setUpcomingSessionsCount(int upcomingSessionsCount) {
        this.upcomingSessionsCount = upcomingSessionsCount;
    }

    public int getCompletedSessionsCount() {
        return completedSessionsCount;
    }

    public void setCompletedSessionsCount(int completedSessionsCount) {
        this.completedSessionsCount = completedSessionsCount;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }
}
