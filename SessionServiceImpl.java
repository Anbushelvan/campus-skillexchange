package com.campus.skill_exchange.service.impl;

import com.campus.skill_exchange.dto.SessionScheduleDto;
import com.campus.skill_exchange.entity.ExchangeRequest;
import com.campus.skill_exchange.entity.Session;
import com.campus.skill_exchange.entity.Skill;
import com.campus.skill_exchange.entity.enums.RequestStatus;
import com.campus.skill_exchange.entity.enums.SessionStatus;
import com.campus.skill_exchange.exception.InvalidOperationException;
import com.campus.skill_exchange.exception.ResourceNotFoundException;
import com.campus.skill_exchange.repository.ExchangeRequestRepository;
import com.campus.skill_exchange.repository.SessionRepository;
import com.campus.skill_exchange.repository.SkillRepository;
import com.campus.skill_exchange.service.SessionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * Implementation of SessionService managing scheduling, completion, and tracking.
 */
@Service
@Transactional
public class SessionServiceImpl implements SessionService {

    private final SessionRepository sessionRepository;
    private final ExchangeRequestRepository exchangeRequestRepository;
    private final SkillRepository skillRepository;

    public SessionServiceImpl(SessionRepository sessionRepository,
                              ExchangeRequestRepository exchangeRequestRepository,
                              SkillRepository skillRepository) {
        this.sessionRepository = sessionRepository;
        this.exchangeRequestRepository = exchangeRequestRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public Session scheduleSession(Long userId, SessionScheduleDto dto) {
        ExchangeRequest request = exchangeRequestRepository.findById(dto.getRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Exchange request not found with ID: " + dto.getRequestId()));

        // Verification 1: Request must be accepted
        if (request.getStatus() != RequestStatus.ACCEPTED) {
            throw new InvalidOperationException("Sessions can only be scheduled for accepted exchange requests.");
        }

        // Verification 2: User must be a participant in the request
        boolean isParticipant = Objects.equals(request.getSender().getId(), userId) ||
                                Objects.equals(request.getReceiver().getId(), userId);
        if (!isParticipant) {
            throw new InvalidOperationException("You are not authorized to schedule a session for this exchange request.");
        }

        Skill skill = skillRepository.findById(dto.getSkillId())
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found with ID: " + dto.getSkillId()));

        Session session = new Session(
                request,
                skill,
                dto.getSessionDate(),
                dto.getSessionTime().trim(),
                dto.getMeetingType(),
                dto.getNotes() != null ? dto.getNotes().trim() : ""
        );

        return sessionRepository.save(session);
    }

    @Override
    public Session completeSession(Long sessionId, Long userId) {
        Session session = getById(sessionId);
        verifyParticipant(session, userId);

        if (session.getStatus() != SessionStatus.SCHEDULED) {
            throw new InvalidOperationException("Only scheduled sessions can be marked as completed.");
        }

        session.setStatus(SessionStatus.COMPLETED);
        return sessionRepository.save(session);
    }

    @Override
    public Session cancelSession(Long sessionId, Long userId) {
        Session session = getById(sessionId);
        verifyParticipant(session, userId);

        if (session.getStatus() != SessionStatus.SCHEDULED) {
            throw new InvalidOperationException("Only scheduled sessions can be cancelled.");
        }

        session.setStatus(SessionStatus.CANCELLED);
        return sessionRepository.save(session);
    }

    @Override
    @Transactional(readOnly = true)
    public Session getById(Long id) {
        return sessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found with ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Session> getUpcomingSessions(Long userId) {
        return sessionRepository.findByUserIdAndStatus(userId, SessionStatus.SCHEDULED);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Session> getCompletedSessions(Long userId) {
        return sessionRepository.findByUserIdAndStatus(userId, SessionStatus.COMPLETED);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Session> getAllSessions(Long userId) {
        return sessionRepository.findAllByUserId(userId);
    }

    private void verifyParticipant(Session session, Long userId) {
        Long senderId = session.getExchangeRequest().getSender().getId();
        Long receiverId = session.getExchangeRequest().getReceiver().getId();

        if (!Objects.equals(senderId, userId) && !Objects.equals(receiverId, userId)) {
            throw new InvalidOperationException("You are not a participant in this learning session.");
        }
    }
}
