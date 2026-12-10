package com.campus.skill_exchange.dto;

import com.campus.skill_exchange.entity.Skill;
import com.campus.skill_exchange.entity.User;

/**
 * DTO representing a matched peer for skill exchange.
 * Supports both one-way matching and two-way mutual matching.
 */
public class SkillMatchDto {

    private User partner;
    private Skill partnerTeachesSkill;
    private Skill partnerWantsSkill;
    private boolean mutual;
    private Double partnerRating;

    public SkillMatchDto() {
    }

    public SkillMatchDto(User partner, Skill partnerTeachesSkill, Skill partnerWantsSkill, boolean mutual, Double partnerRating) {
        this.partner = partner;
        this.partnerTeachesSkill = partnerTeachesSkill;
        this.partnerWantsSkill = partnerWantsSkill;
        this.mutual = mutual;
        this.partnerRating = partnerRating;
    }

    public User getPartner() {
        return partner;
    }

    public void setPartner(User partner) {
        this.partner = partner;
    }

    public Skill getPartnerTeachesSkill() {
        return partnerTeachesSkill;
    }

    public void setPartnerTeachesSkill(Skill partnerTeachesSkill) {
        this.partnerTeachesSkill = partnerTeachesSkill;
    }

    public Skill getPartnerWantsSkill() {
        return partnerWantsSkill;
    }

    public void setPartnerWantsSkill(Skill partnerWantsSkill) {
        this.partnerWantsSkill = partnerWantsSkill;
    }

    public boolean isMutual() {
        return mutual;
    }

    public void setMutual(boolean mutual) {
        this.mutual = mutual;
    }

    public Double getPartnerRating() {
        return partnerRating;
    }

    public void setPartnerRating(Double partnerRating) {
        this.partnerRating = partnerRating;
    }
}
