package com.campus.skill_exchange.service;

import com.campus.skill_exchange.dto.DashboardSummaryDto;
import com.campus.skill_exchange.dto.UserLoginDto;
import com.campus.skill_exchange.dto.UserProfileDto;
import com.campus.skill_exchange.dto.UserRegistrationDto;
import com.campus.skill_exchange.entity.User;

import java.util.List;

/**
 * Service interface for Student Account and Profile operations.
 */
public interface UserService {

    User register(UserRegistrationDto dto);

    User login(UserLoginDto dto);

    User getById(Long id);

    User getByIdWithSkills(Long id);

    User updateProfile(Long userId, UserProfileDto dto);

    Double getAverageRating(Long userId);

    DashboardSummaryDto getDashboardSummary(Long userId);

    List<User> getAllUsers();
}
