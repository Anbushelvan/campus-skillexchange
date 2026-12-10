package com.campus.skill_exchange.repository;

import com.campus.skill_exchange.entity.Skill;
import com.campus.skill_exchange.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA Repository for User entity operations.
 * Demonstrates: Query derivation, JPQL custom queries, JOINs, parameters.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    /**
     * Search for students teaching a specific skill by skill name search term, excluding the logged-in user.
     */
    @Query("SELECT DISTINCT u FROM User u JOIN u.teachingSkills s " +
           "WHERE (LOWER(s.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "   OR LOWER(u.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "   OR LOWER(u.department) LIKE LOWER(CONCAT('%', :query, '%'))) " +
           "AND u.id != :excludeUserId")
    List<User> searchStudentsForSkill(@Param("query") String query, @Param("excludeUserId") Long excludeUserId);

    /**
     * Finds students who teach any skill from a provided set of learning targets, excluding the requester.
     */
    @Query("SELECT DISTINCT u FROM User u JOIN u.teachingSkills s " +
           "WHERE s IN :skills AND u.id != :currentUserId")
    List<User> findStudentsTeachingAnyOf(@Param("skills") Collection<Skill> skills, @Param("currentUserId") Long currentUserId);

    /**
     * Fetch user with initialized collections to avoid LazyInitializationException.
     */
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.teachingSkills LEFT JOIN FETCH u.learningSkills WHERE u.id = :id")
    Optional<User> findByIdWithSkills(@Param("id") Long id);
}
