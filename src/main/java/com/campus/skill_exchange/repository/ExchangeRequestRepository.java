package com.campus.skill_exchange.repository;

import com.campus.skill_exchange.entity.ExchangeRequest;
import com.campus.skill_exchange.entity.Skill;
import com.campus.skill_exchange.entity.User;
import com.campus.skill_exchange.entity.enums.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA Repository for skill exchange proposals.
 */
@Repository
public interface ExchangeRequestRepository extends JpaRepository<ExchangeRequest, Long> {

    List<ExchangeRequest> findBySenderOrderByCreatedAtDesc(User sender);

    List<ExchangeRequest> findByReceiverOrderByCreatedAtDesc(User receiver);

    List<ExchangeRequest> findByReceiverAndStatusOrderByCreatedAtDesc(User receiver, RequestStatus status);

    long countByReceiverAndStatus(User receiver, RequestStatus status);

    boolean existsBySenderAndReceiverAndRequestedSkillAndStatus(User sender, User receiver, Skill requestedSkill, RequestStatus status);

    boolean existsBySenderAndReceiverAndStatus(User sender, User receiver, RequestStatus status);

    @Query("SELECT r FROM ExchangeRequest r WHERE (r.sender.id = :userId OR r.receiver.id = :userId) ORDER BY r.createdAt DESC")
    List<ExchangeRequest> findAllByUserId(@Param("userId") Long userId);
}
