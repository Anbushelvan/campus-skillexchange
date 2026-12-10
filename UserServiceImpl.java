package com.campus.skill_exchange.service.impl;

import com.campus.skill_exchange.dto.DashboardSummaryDto;
import com.campus.skill_exchange.dto.UserLoginDto;
import com.campus.skill_exchange.dto.UserProfileDto;
import com.campus.skill_exchange.dto.UserRegistrationDto;
import com.campus.skill_exchange.entity.User;
import com.campus.skill_exchange.entity.enums.RequestStatus;
import com.campus.skill_exchange.entity.enums.SessionStatus;
import com.campus.skill_exchange.exception.DuplicateResourceException;
import com.campus.skill_exchange.exception.InvalidOperationException;
import com.campus.skill_exchange.exception.ResourceNotFoundException;
import com.campus.skill_exchange.repository.ExchangeRequestRepository;
import com.campus.skill_exchange.repository.FeedbackRepository;
import com.campus.skill_exchange.repository.SessionRepository;
import com.campus.skill_exchange.repository.UserRepository;
import com.campus.skill_exchange.service.SkillMatchService;
import com.campus.skill_exchange.service.UserService;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of UserService managing business logic for users.
 * Demonstrates: Dependency Injection (@Autowired/Constructor),
 * Transaction management (@Transactional), Exception handling, Data validation.
 */
@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ExchangeRequestRepository exchangeRequestRepository;
    private final SessionRepository sessionRepository;
    private final FeedbackRepository feedbackRepository;
    private final SkillMatchService skillMatchService;

    public UserServiceImpl(UserRepository userRepository,
                           ExchangeRequestRepository exchangeRequestRepository,
                           SessionRepository sessionRepository,
                           FeedbackRepository feedbackRepository,
                           @Lazy SkillMatchService skillMatchService) {
        this.userRepository = userRepository;
        this.exchangeRequestRepository = exchangeRequestRepository;
        this.sessionRepository = sessionRepository;
        this.feedbackRepository = feedbackRepository;
        this.skillMatchService = skillMatchService;
    }

    @Override
    public User register(UserRegistrationDto dto) {
        if (userRepository.existsByEmail(dto.getEmail().trim().toLowerCase())) {
            throw new DuplicateResourceException("An account with email " + dto.getEmail() + " already exists.");
        }

        User user = new User(
                dto.getName().trim(),
                dto.getEmail().trim().toLowerCase(),
                dto.getPassword(),
                dto.getDepartment().trim(),
                dto.getYear().trim(),
                dto.getBio() != null ? dto.getBio().trim() : ""
        );

        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User login(UserLoginDto dto) {
        User user = userRepository.findByEmail(dto.getEmail().trim().toLowerCase())
                .orElseThrow(() -> new InvalidOperationException("Invalid email or password."));

        if (!user.getPassword().equals(dto.getPassword())) {
            throw new InvalidOperationException("Invalid email or password.");
        }

        return user;
    }

    @Override
    @Transactional(readOnly = true)
    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public User getByIdWithSkills(Long id) {
        return userRepository.findByIdWithSkills(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }

    @Override
    public User updateProfile(Long userId, UserProfileDto dto) {
        User user = getById(userId);
        user.setName(dto.getName().trim());
        user.setDepartment(dto.getDepartment().trim());
        user.setYear(dto.getYear().trim());
        user.setBio(dto.getBio() != null ? dto.getBio().trim() : "");
        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Double getAverageRating(Long userId) {
        Double avg = feedbackRepository.calculateAverageRatingForUser(userId);
        if (avg == null) {
            return 0.0;
        }
        return Math.round(avg * 10.0) / 10.0;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryDto getDashboardSummary(Long userId) {
        User user = getByIdWithSkills(userId);

        DashboardSummaryDto summary = new DashboardSummaryDto();
        summary.setUser(user);
        summary.setTeachingSkillsCount(user.getTeachingSkills().size());
        summary.setLearningSkillsCount(user.getLearningSkills().size());
        summary.setPendingRequestsCount((int) exchangeRequestRepository.countByReceiverAndStatus(user, RequestStatus.PENDING));
        summary.setUpcomingSessionsCount((int) sessionRepository.countByUserIdAndStatus(userId, SessionStatus.SCHEDULED));
        summary.setCompletedSessionsCount((int) sessionRepository.countByUserIdAndStatus(userId, SessionStatus.COMPLETED));
        summary.setAverageRating(getAverageRating(userId));

        // Calculate skill matches count
        int matchCount = skillMatchService.findMatchesForUser(userId).size();
        summary.setSkillMatchesCount(matchCount);

        return summary;
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
