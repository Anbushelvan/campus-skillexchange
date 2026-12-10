package com.campus.skill_exchange.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO for initiating a peer skill exchange request.
 */
public class ExchangeRequestDto {

    @NotNull(message = "Target student is required")
    private Long receiverId;

    @NotNull(message = "Requested skill must be selected")
    private Long requestedSkillId;

    @NotNull(message = "Offered skill must be selected")
    private Long offeredSkillId;

    @Size(max = 500, message = "Message cannot exceed 500 characters")
    private String message;

    public ExchangeRequestDto() {
    }

    public ExchangeRequestDto(Long receiverId, Long requestedSkillId, Long offeredSkillId, String message) {
        this.receiverId = receiverId;
        this.requestedSkillId = requestedSkillId;
        this.offeredSkillId = offeredSkillId;
        this.message = message;
    }

    public Long getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(Long receiverId) {
        this.receiverId = receiverId;
    }

    public Long getRequestedSkillId() {
        return requestedSkillId;
    }

    public void setRequestedSkillId(Long requestedSkillId) {
        this.requestedSkillId = requestedSkillId;
    }

    public Long getOfferedSkillId() {
        return offeredSkillId;
    }

    public void setOfferedSkillId(Long offeredSkillId) {
        this.offeredSkillId = offeredSkillId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
