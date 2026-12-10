package com.campus.skill_exchange.dto;

import com.campus.skill_exchange.entity.enums.MeetingType;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * DTO for scheduling a learning session from an accepted request.
 */
public class SessionScheduleDto {

    @NotNull(message = "Associated exchange request ID is required")
    private Long requestId;

    @NotNull(message = "Skill must be specified")
    private Long skillId;

    @NotNull(message = "Session date is required")
    @FutureOrPresent(message = "Session date must be today or in the future")
    private LocalDate sessionDate;

    @NotBlank(message = "Session time is required (e.g. 15:30 or 3:30 PM)")
    private String sessionTime;

    @NotNull(message = "Meeting format is required")
    private MeetingType meetingType = MeetingType.ONLINE;

    private String notes;

    public SessionScheduleDto() {
    }

    public SessionScheduleDto(Long requestId, Long skillId, LocalDate sessionDate, String sessionTime,
                              MeetingType meetingType, String notes) {
        this.requestId = requestId;
        this.skillId = skillId;
        this.sessionDate = sessionDate;
        this.sessionTime = sessionTime;
        this.meetingType = meetingType;
        this.notes = notes;
    }

    public Long getRequestId() {
        return requestId;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }

    public Long getSkillId() {
        return skillId;
    }

    public void setSkillId(Long skillId) {
        this.skillId = skillId;
    }

    public LocalDate getSessionDate() {
        return sessionDate;
    }

    public void setSessionDate(LocalDate sessionDate) {
        this.sessionDate = sessionDate;
    }

    public String getSessionTime() {
        return sessionTime;
    }

    public void setSessionTime(String sessionTime) {
        this.sessionTime = sessionTime;
    }

    public MeetingType getMeetingType() {
        return meetingType;
    }

    public void setMeetingType(MeetingType meetingType) {
        this.meetingType = meetingType;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
