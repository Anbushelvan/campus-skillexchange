package com.campus.skill_exchange.service.impl;

import com.campus.skill_exchange.dto.ExchangeRequestDto;
import com.campus.skill_exchange.entity.ExchangeRequest;
import com.campus.skill_exchange.entity.Skill;
import com.campus.skill_exchange.entity.User;
import com.campus.skill_exchange.entity.enums.RequestStatus;
import com.campus.skill_exchange.exception.DuplicateResourceException;
import com.campus.skill_exchange.exception.InvalidOperationException;
import com.campus.skill_exchange.exception.ResourceNotFoundException;
import com.campus.skill_exchange.repository.ExchangeRequestRepository;
import com.campus.skill_exchange.repository.SkillRepository;
import com.campus.skill_exchange.repository.UserRepository;
import com.campus.skill_exchange.service.ExchangeRequestService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Implementation of ExchangeRequestService managing peer proposals and validation.
 */
@Service
@Transactional
public class ExchangeRequestServiceImpl implements ExchangeRequestService {

    private final ExchangeRequestRepository exchangeRequestRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;

    public ExchangeRequestServiceImpl(ExchangeRequestRepository exchangeRequestRepository,
                                      UserRepository userRepository,
                                      SkillRepository skillRepository) {
        this.exchangeRequestRepository = exchangeRequestRepository;
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public ExchangeRequest sendRequest(Long senderId, ExchangeRequestDto dto) {
        // Validation 1: Prevent sending request to oneself
        if (Objects.equals(senderId, dto.getReceiverId())) {
            throw new InvalidOperationException("You cannot send a skill exchange request to yourself.");
        }

        // Validation 2: Ensure users exist
        User sender = userRepository.findByIdWithSkills(senderId)
                .orElseThrow(() -> new ResourceNotFoundException("Sender user not found with ID: " + senderId));
        User receiver = userRepository.findByIdWithSkills(dto.getReceiverId())
                .orElseThrow(() -> new ResourceNotFoundException("Target user not found with ID: " + dto.getReceiverId()));

        // Validation 3: Ensure skills exist
        Skill requestedSkill = skillRepository.findById(dto.getRequestedSkillId())
                .orElseThrow(() -> new ResourceNotFoundException("Requested skill not found with ID: " + dto.getRequestedSkillId()));
        Skill offeredSkill = skillRepository.findById(dto.getOfferedSkillId())
                .orElseThrow(() -> new ResourceNotFoundException("Offered skill not found with ID: " + dto.getOfferedSkillId()));

        // Validation 4: Cannot request and offer the same skill
        if (Objects.equals(requestedSkill.getId(), offeredSkill.getId())) {
            throw new InvalidOperationException("Requested skill and offered skill cannot be the same.");
        }

        // Validation 5: Prevent duplicate pending requests
        boolean pendingExists = exchangeRequestRepository.existsBySenderAndReceiverAndRequestedSkillAndStatus(
                sender, receiver, requestedSkill, RequestStatus.PENDING);
        if (pendingExists) {
            throw new DuplicateResourceException("You already have an active pending request with " + receiver.getName() + " for " + requestedSkill.getName() + ".");
        }

        ExchangeRequest request = new ExchangeRequest(
                sender,
                receiver,
                requestedSkill,
                offeredSkill,
                dto.getMessage() != null ? dto.getMessage().trim() : ""
        );

        return exchangeRequestRepository.save(request);
    }

    @Override
    public ExchangeRequest acceptRequest(Long requestId, Long receiverId) {
        ExchangeRequest request = getById(requestId);

        if (!Objects.equals(request.getReceiver().getId(), receiverId)) {
            throw new InvalidOperationException("Unauthorized: Only the recipient can accept this request.");
        }

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new InvalidOperationException("This request has already been " + request.getStatus().name().toLowerCase() + ".");
        }

        request.setStatus(RequestStatus.ACCEPTED);
        return exchangeRequestRepository.save(request);
    }

    @Override
    public ExchangeRequest rejectRequest(Long requestId, Long receiverId) {
        ExchangeRequest request = getById(requestId);

        if (!Objects.equals(request.getReceiver().getId(), receiverId)) {
            throw new InvalidOperationException("Unauthorized: Only the recipient can reject this request.");
        }

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new InvalidOperationException("This request has already been " + request.getStatus().name().toLowerCase() + ".");
        }

        request.setStatus(RequestStatus.REJECTED);
        return exchangeRequestRepository.save(request);
    }

    @Override
    @Transactional(readOnly = true)
    public ExchangeRequest getById(Long id) {
        return exchangeRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exchange request not found with ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExchangeRequest> getSentRequests(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        return exchangeRequestRepository.findBySenderOrderByCreatedAtDesc(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExchangeRequest> getReceivedRequests(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        return exchangeRequestRepository.findByReceiverOrderByCreatedAtDesc(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExchangeRequest> getPendingReceivedRequests(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        return exchangeRequestRepository.findByReceiverAndStatusOrderByCreatedAtDesc(user, RequestStatus.PENDING);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExchangeRequest> getAcceptedRequests(Long userId) {
        List<ExchangeRequest> all = exchangeRequestRepository.findAllByUserId(userId);
        return all.stream()
                .filter(r -> r.getStatus() == RequestStatus.ACCEPTED)
                .collect(Collectors.toList());
    }
}
