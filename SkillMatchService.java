package com.campus.skill_exchange.service;

import com.campus.skill_exchange.dto.SkillMatchDto;
import java.util.List;

/**
 * Service interface for computing peer skill matching.
 */
public interface SkillMatchService {

    /**
     * Finds potential learning partners for the given user.
     * Identifies both one-way matches (candidate teaches what user wants)
     * and two-way mutual matches (they also want what user teaches).
     */
    List<SkillMatchDto> findMatchesForUser(Long userId);
}
