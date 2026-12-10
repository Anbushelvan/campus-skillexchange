package com.campus.skill_exchange.service.impl;

import com.campus.skill_exchange.entity.Skill;
import com.campus.skill_exchange.entity.User;
import com.campus.skill_exchange.exception.DuplicateResourceException;
import com.campus.skill_exchange.exception.ResourceNotFoundException;
import com.campus.skill_exchange.repository.SkillRepository;
import com.campus.skill_exchange.repository.UserRepository;
import com.campus.skill_exchange.service.SkillService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of SkillService handling skill catalog and profile mappings.
 * Demonstrates: Encapsulation, Collections (Set uniqueness), Transactional mutations.
 */
@Service
@Transactional
public class SkillServiceImpl implements SkillService {

    private final SkillRepository skillRepository;
    private final UserRepository userRepository;

    public SkillServiceImpl(SkillRepository skillRepository, UserRepository userRepository) {
        this.skillRepository = skillRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Skill> getAllSkills() {
        return skillRepository.findAllByOrderByNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Skill getById(Long id) {
        return skillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found with ID: " + id));
    }

    @Override
    public Skill createSkillIfAbsent(String name, String category) {
        return skillRepository.findByNameIgnoreCase(name.trim())
                .orElseGet(() -> skillRepository.save(new Skill(name.trim(), category.trim())));
    }

    @Override
    public void addTeachingSkill(Long userId, Long skillId) {
        User user = userRepository.findByIdWithSkills(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        Skill skill = getById(skillId);

        if (user.getTeachingSkills().contains(skill)) {
            throw new DuplicateResourceException("You have already added '" + skill.getName() + "' to your teaching skills.");
        }

        user.addTeachingSkill(skill);
        userRepository.save(user);
    }

    @Override
    public void removeTeachingSkill(Long userId, Long skillId) {
        User user = userRepository.findByIdWithSkills(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        Skill skill = getById(skillId);

        user.removeTeachingSkill(skill);
        userRepository.save(user);
    }

    @Override
    public void addLearningSkill(Long userId, Long skillId) {
        User user = userRepository.findByIdWithSkills(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        Skill skill = getById(skillId);

        if (user.getLearningSkills().contains(skill)) {
            throw new DuplicateResourceException("You have already added '" + skill.getName() + "' to your learning skills.");
        }

        user.addLearningSkill(skill);
        userRepository.save(user);
    }

    @Override
    public void removeLearningSkill(Long userId, Long skillId) {
        User user = userRepository.findByIdWithSkills(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        Skill skill = getById(skillId);

        user.removeLearningSkill(skill);
        userRepository.save(user);
    }
}
