package com.campus.skill_exchange.service;

import com.campus.skill_exchange.dto.SessionScheduleDto;
import com.campus.skill_exchange.entity.Session;
import java.util.List;

/**
 * Service interface for scheduling and managing learning sessions.
 */
public interface SessionService {

    Session scheduleSession(Long userId, SessionScheduleDto dto);

    Session completeSession(Long sessionId, Long userId);

    Session cancelSession(Long sessionId, Long userId);

    Session getById(Long id);

    List<Session> getUpcomingSessions(Long userId);

    List<Session> getCompletedSessions(Long userId);

    List<Session> getAllSessions(Long userId);
}
