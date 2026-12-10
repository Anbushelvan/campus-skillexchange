package com.campus.skill_exchange.repository;

import com.campus.skill_exchange.entity.Feedback;
import com.campus.skill_exchange.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA Repository for student feedback and ratings.
 * Demonstrates: Aggregation functions (AVG, COUNT), JPQL joins.
 */
@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    boolean existsBySessionIdAndGiverId(Long sessionId, Long giverId);

    List<Feedback> findByReceiverOrderByCreatedAtDesc(User receiver);

    List<Feedback> findBySessionId(Long sessionId);

    @Query("SELECT AVG(f.rating) FROM Feedback f WHERE f.receiver.id = :userId")
    Double calculateAverageRatingForUser(@Param("userId") Long userId);

    @Query("SELECT COUNT(f) FROM Feedback f WHERE f.receiver.id = :userId")
    long countRatingsForUser(@Param("userId") Long userId);
}
