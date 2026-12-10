package com.campus.skill_exchange.service;

import com.campus.skill_exchange.entity.Skill;
import java.util.List;

/**
 * Service interface for Skill Catalog and Student Skill association.
 */
public interface SkillService {

    List<Skill> getAllSkills();

    Skill getById(Long id);

    Skill createSkillIfAbsent(String name, String category);

    void addTeachingSkill(Long userId, Long skillId);

    void removeTeachingSkill(Long userId, Long skillId);

    void addLearningSkill(Long userId, Long skillId);

    void removeLearningSkill(Long userId, Long skillId);
}
