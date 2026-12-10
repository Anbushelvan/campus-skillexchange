package com.campus.skill_exchange.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO for updating student profile information.
 */
public class UserProfileDto {

    @NotBlank(message = "Full name cannot be blank")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Department cannot be blank")
    private String department;

    @NotBlank(message = "Academic year cannot be blank")
    private String year;

    private String bio;

    public UserProfileDto() {
    }

    public UserProfileDto(String name, String department, String year, String bio) {
        this.name = name;
        this.department = department;
        this.year = year;
        this.bio = bio;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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
}
