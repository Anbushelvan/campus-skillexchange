package com.campus.skill_exchange.repository;

import com.campus.skill_exchange.entity.Session;
import com.campus.skill_exchange.entity.enums.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA Repository for learning session management.
 */
@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {

    @Query("SELECT s FROM Session s WHERE (s.exchangeRequest.sender.id = :userId OR s.exchangeRequest.receiver.id = :userId) " +
           "AND s.status = :status ORDER BY s.sessionDate ASC, s.sessionTime ASC")
    List<Session> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") SessionStatus status);

    @Query("SELECT s FROM Session s WHERE (s.exchangeRequest.sender.id = :userId OR s.exchangeRequest.receiver.id = :userId) " +
           "ORDER BY s.sessionDate DESC, s.sessionTime DESC")
    List<Session> findAllByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(s) FROM Session s WHERE (s.exchangeRequest.sender.id = :userId OR s.exchangeRequest.receiver.id = :userId) " +
           "AND s.status = :status")
    long countByUserIdAndStatus(@Param("userId") Long userId, @Param("status") SessionStatus status);

    List<Session> findByExchangeRequestId(Long requestId);
}
