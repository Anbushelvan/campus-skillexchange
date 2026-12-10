package com.campus.skill_exchange.service.impl;

import com.campus.skill_exchange.dto.SkillMatchDto;
import com.campus.skill_exchange.entity.Skill;
import com.campus.skill_exchange.entity.User;
import com.campus.skill_exchange.exception.ResourceNotFoundException;
import com.campus.skill_exchange.repository.FeedbackRepository;
import com.campus.skill_exchange.repository.UserRepository;
import com.campus.skill_exchange.service.SkillMatchService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Implementation of SkillMatchService implementing the matching algorithm.
 * 
 * Algorithm Explanation for Interview:
 * 1. Retrieve current student's learning skills (Skills I want) and teaching skills (Skills I offer).
 * 2. Find all other registered students who teach at least one skill the current student wants to learn.
 * 3. For each candidate peer:
 *    a) Identify the skill they can teach the current student ('matchedSkill').
 *    b) Check if any skill the current student teaches is present in the candidate's learning skills ('mutualSkill').
 *    c) If both conditions match, flag as a 'Mutual Skill Match' (Two-way exchange).
 *    d) Otherwise, flag as a standard one-way match.
 * 4. Fetch the peer's average rating and sort results so Mutual Matches appear at the top.
 */
@Service
@Transactional(readOnly = true)
public class SkillMatchServiceImpl implements SkillMatchService {

    private final UserRepository userRepository;
    private final FeedbackRepository feedbackRepository;

    public SkillMatchServiceImpl(UserRepository userRepository, FeedbackRepository feedbackRepository) {
        this.userRepository = userRepository;
        this.feedbackRepository = feedbackRepository;
    }

    @Override
    public List<SkillMatchDto> findMatchesForUser(Long userId) {
        User currentUser = userRepository.findByIdWithSkills(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        Set<Skill> myWants = currentUser.getLearningSkills();
        Set<Skill> myTeaches = currentUser.getTeachingSkills();

        // If the user hasn't specified any skills they want to learn, no matches can be formed yet
        if (myWants == null || myWants.isEmpty()) {
            return Collections.emptyList();
        }

        // Find candidate students who teach at least one skill the current student wants
        List<User> candidates = userRepository.findStudentsTeachingAnyOf(myWants, currentUser.getId());
        List<SkillMatchDto> matches = new ArrayList<>();

        for (User candidate : candidates) {
            // Find which skill the candidate teaches that the current user wants
            Skill matchedTeachSkill = null;
            for (Skill skill : candidate.getTeachingSkills()) {
                if (myWants.contains(skill)) {
                    matchedTeachSkill = skill;
                    break;
                }
            }

            if (matchedTeachSkill == null) {
                continue;
            }

            // Check if there is a mutual match: Does the candidate want any skill that current user teaches?
            Skill mutualLearnSkill = null;
            boolean isMutual = false;
            if (myTeaches != null && !myTeaches.isEmpty()) {
                for (Skill skill : candidate.getLearningSkills()) {
                    if (myTeaches.contains(skill)) {
                        mutualLearnSkill = skill;
                        isMutual = true;
                        break;
                    }
                }
            }

            // Calculate candidate's average rating
            Double rating = feedbackRepository.calculateAverageRatingForUser(candidate.getId());
            Double formattedRating = (rating != null) ? Math.round(rating * 10.0) / 10.0 : 0.0;

            matches.add(new SkillMatchDto(
                    candidate,
                    matchedTeachSkill,
                    mutualLearnSkill,
                    isMutual,
                    formattedRating
            ));
        }

        // Sort: Mutual matches first, then by highest rating descending
        matches.sort((m1, m2) -> {
            if (m1.isMutual() != m2.isMutual()) {
                return m1.isMutual() ? -1 : 1;
            }
            return Double.compare(m2.getPartnerRating(), m1.getPartnerRating());
        });

        return matches;
    }
}
