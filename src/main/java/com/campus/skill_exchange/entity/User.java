package com.campus.skill_exchange.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Entity representing a student registered on Campus Skill Exchange.
 * Demonstrates: OOP Encapsulation, Relationships (@ManyToMany), Collections (Set),
 * Lifecycle callbacks (@PrePersist).
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 100)
    private String department;

    @Column(nullable = false, length = 50)
    private String year;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Skills this student can teach
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "user_teaching_skills",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    private Set<Skill> teachingSkills = new HashSet<>();

    // Skills this student wants to learn
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "user_learning_skills",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    private Set<Skill> learningSkills = new HashSet<>();

    public User() {
    }

    public User(String name, String email, String password, String department, String year, String bio) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.department = department;
        this.year = year;
        this.bio = bio;
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    // Helper methods for managing skill collections
    public void addTeachingSkill(Skill skill) {
        this.teachingSkills.add(skill);
    }

    public void removeTeachingSkill(Skill skill) {
        this.teachingSkills.remove(skill);
    }

    public void addLearningSkill(Skill skill) {
        this.learningSkills.add(skill);
    }

    public void removeLearningSkill(Skill skill) {
        this.learningSkills.remove(skill);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getYear() {
        return year;
    }

    public void setYear(String year) {
        this.year = year;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Set<Skill> getTeachingSkills() {
        return teachingSkills;
    }

    public void setTeachingSkills(Set<Skill> teachingSkills) {
        this.teachingSkills = teachingSkills;
    }

    public Set<Skill> getLearningSkills() {
        return learningSkills;
    }

    public void setLearningSkills(Set<Skill> learningSkills) {
        this.learningSkills = learningSkills;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(id, user.id) || Objects.equals(email, user.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email);
    }
}
