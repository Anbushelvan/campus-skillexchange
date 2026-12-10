-- ===================================================================
-- CAMPUS SKILL EXCHANGE - DATABASE SCHEMA & SAMPLE DATA
-- Target DBMS: MySQL 8.x
-- Database: campus_skill_exchange
-- ===================================================================

CREATE DATABASE IF NOT EXISTS campus_skill_exchange;
USE campus_skill_exchange;

-- -------------------------------------------------------------------
-- 1. DROP EXISTING TABLES (Reverse foreign key order)
-- -------------------------------------------------------------------
DROP TABLE IF EXISTS feedback;
DROP TABLE IF EXISTS sessions;
DROP TABLE IF EXISTS exchange_requests;
DROP TABLE IF EXISTS user_learning_skills;
DROP TABLE IF EXISTS user_teaching_skills;
DROP TABLE IF EXISTS skills;
DROP TABLE IF EXISTS users;

-- -------------------------------------------------------------------
-- 2. CREATE TABLES
-- -------------------------------------------------------------------

-- Users Table
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    department VARCHAR(100) NOT NULL,
    year VARCHAR(50) NOT NULL,
    bio TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Skills Table
CREATE TABLE skills (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    category VARCHAR(100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- User Teaching Skills (Many-to-Many Bridge Table)
CREATE TABLE user_teaching_skills (
    user_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, skill_id),
    CONSTRAINT fk_teaching_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_teaching_skill FOREIGN KEY (skill_id) REFERENCES skills (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- User Learning Skills (Many-to-Many Bridge Table)
CREATE TABLE user_learning_skills (
    user_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, skill_id),
    CONSTRAINT fk_learning_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_learning_skill FOREIGN KEY (skill_id) REFERENCES skills (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Exchange Requests Table
CREATE TABLE exchange_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sender_id BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,
    requested_skill_id BIGINT NOT NULL,
    offered_skill_id BIGINT NOT NULL,
    message TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_request_sender FOREIGN KEY (sender_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_request_receiver FOREIGN KEY (receiver_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_request_req_skill FOREIGN KEY (requested_skill_id) REFERENCES skills (id),
    CONSTRAINT fk_request_off_skill FOREIGN KEY (offered_skill_id) REFERENCES skills (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Learning Sessions Table
CREATE TABLE sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    session_date DATE NOT NULL,
    session_time VARCHAR(50) NOT NULL,
    meeting_type VARCHAR(20) NOT NULL DEFAULT 'ONLINE',
    notes TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_session_request FOREIGN KEY (request_id) REFERENCES exchange_requests (id) ON DELETE CASCADE,
    CONSTRAINT fk_session_skill FOREIGN KEY (skill_id) REFERENCES skills (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Feedback & Ratings Table
CREATE TABLE feedback (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id BIGINT NOT NULL,
    giver_id BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,
    rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_feedback_session FOREIGN KEY (session_id) REFERENCES sessions (id) ON DELETE CASCADE,
    CONSTRAINT fk_feedback_giver FOREIGN KEY (giver_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_feedback_receiver FOREIGN KEY (receiver_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT uq_session_giver UNIQUE (session_id, giver_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- -------------------------------------------------------------------
-- 3. INSERT PREDEFINED SKILLS
-- -------------------------------------------------------------------
INSERT INTO skills (id, name, category) VALUES
(1, 'Java', 'Programming'),
(2, 'Python', 'Programming'),
(3, 'SQL', 'Database'),
(4, 'HTML', 'Frontend'),
(5, 'CSS', 'Frontend'),
(6, 'JavaScript', 'Programming'),
(7, 'React', 'Frontend'),
(8, 'Spring Boot', 'Backend'),
(9, 'Git', 'Tools'),
(10, 'Communication', 'Soft Skills'),
(11, 'Data Structures', 'Computer Science'),
(12, 'UI/UX', 'Design'),
(13, 'TypeScript', 'Programming'),
(14, 'Node.js', 'Backend'),
(15, 'Data Analysis', 'Data'),
(16, 'Public Speaking', 'Soft Skills'),
(17, 'Excel', 'Productivity'),
(18, 'Figma', 'Design'),
(19, 'Docker', 'Tools'),
(20, 'Machine Learning', 'Data'),
(21, 'Kotlin', 'Programming'),
(22, 'Cybersecurity', 'Technology'),
(23, 'Cloud Fundamentals', 'Technology'),
(24, 'Technical Writing', 'Communication');

-- -------------------------------------------------------------------
-- 4. INSERT SAMPLE USERS (Password for all: password123)
-- -------------------------------------------------------------------
INSERT INTO users (id, name, email, password, department, year, bio) VALUES
(1, 'Rahul Sharma', 'rahul@campus.edu', 'password123', 'Computer Science & Engineering', '3rd Year', 'Passionate backend developer and competitive coder. Excited to help fellow students learn Java and database design.'),
(2, 'Priya Patel', 'priya@campus.edu', 'password123', 'Information Technology', '3rd Year', 'Frontend enthusiast who loves building clean web apps with React and modern UI/UX design.'),
(3, 'Arun Kumar', 'arun@campus.edu', 'password123', 'Electronics & Communication', '2nd Year', 'Exploring Python scripting, automation, and looking forward to mastering relational databases.'),
(4, 'Ananya Rao', 'ananya@campus.edu', 'password123', 'Data Science', '2nd Year', 'Python enthusiast exploring practical data analysis and machine learning projects.'),
(5, 'Kabir Mehta', 'kabir@campus.edu', 'password123', 'Information Technology', '3rd Year', 'Product-minded designer who prototypes accessible interfaces and collaborates with frontend teams.'),
(6, 'Meera Nair', 'meera@campus.edu', 'password123', 'Business Analytics', '3rd Year', 'Enjoys turning spreadsheets into clear insights and is building confidence with databases.'),
(7, 'Ishaan Das', 'ishaan@campus.edu', 'password123', 'Computer Science & Engineering', '2nd Year', 'A hands-on learner who can help with Git workflows and containerizing small projects.'),
(8, 'Sara Khan', 'sara@campus.edu', 'password123', 'Interaction Design', '3rd Year', 'Design student focused on clear visual systems, usability, and confident presentations.'),
(9, 'Vikram Joshi', 'vikram@campus.edu', 'password123', 'Computer Science & Engineering', '4th Year', 'Backend developer sharing Spring Boot patterns while learning cloud deployment and containers.');

-- -------------------------------------------------------------------
-- 5. MAP TEACHING & LEARNING SKILLS
-- -------------------------------------------------------------------
-- Rahul Sharma (ID 1)
-- Teaches: Java (1), SQL (3)
-- Wants: React (7), Spring Boot (8)
INSERT INTO user_teaching_skills (user_id, skill_id) VALUES (1, 1), (1, 3);
INSERT INTO user_learning_skills (user_id, skill_id) VALUES (1, 7), (1, 8);

-- Priya Patel (ID 2)
-- Teaches: React (7), JavaScript (6)
-- Wants: Java (1), SQL (3)
-- => PERFECT 2-WAY MUTUAL MATCH WITH RAHUL!
INSERT INTO user_teaching_skills (user_id, skill_id) VALUES (2, 7), (2, 6);
INSERT INTO user_learning_skills (user_id, skill_id) VALUES (2, 1), (2, 3);

-- Arun Kumar (ID 3)
-- Teaches: Python (2), Git (9)
-- Wants: SQL (3)
-- => 1-WAY MATCH WITH RAHUL (Rahul teaches SQL, Arun wants SQL)
INSERT INTO user_teaching_skills (user_id, skill_id) VALUES (3, 2), (3, 9);
INSERT INTO user_learning_skills (user_id, skill_id) VALUES (3, 3);

-- Additional peer profiles
INSERT INTO user_teaching_skills (user_id, skill_id) VALUES
(4, 2), (4, 15),
(5, 12), (5, 18),
(6, 17), (6, 15),
(7, 9), (7, 19),
(8, 18), (8, 16),
(9, 8), (9, 21);

INSERT INTO user_learning_skills (user_id, skill_id) VALUES
(4, 20), (4, 3),
(5, 7), (5, 13),
(6, 2), (6, 3),
(7, 1), (7, 11),
(8, 12), (8, 4),
(9, 19), (9, 23);

-- -------------------------------------------------------------------
-- 6. INSERT SAMPLE EXCHANGE REQUEST
-- -------------------------------------------------------------------
-- Priya sent request to Rahul to learn Java and offered to teach React (ACCEPTED)
INSERT INTO exchange_requests (id, sender_id, receiver_id, requested_skill_id, offered_skill_id, message, status) VALUES
(1, 2, 1, 1, 7, 'Hi Rahul! I noticed you are interested in React. I have built several projects in React and would love to exchange sessions for your Java guidance.', 'ACCEPTED');

-- -------------------------------------------------------------------
-- 7. INSERT SAMPLE LEARNING SESSION
-- -------------------------------------------------------------------
-- Completed session for Java basics between Rahul (teacher) and Priya (student)
INSERT INTO sessions (id, request_id, skill_id, session_date, session_time, meeting_type, notes, status) VALUES
(1, 1, 1, '2026-03-20', '16:00', 'ONLINE', 'Java OOP Core: Classes, Objects, Inheritance, and Collections walkthrough via Google Meet.', 'COMPLETED');

-- -------------------------------------------------------------------
-- 8. INSERT SAMPLE FEEDBACK
-- -------------------------------------------------------------------
-- Priya gave Rahul a 5-star rating for the completed session
INSERT INTO feedback (id, session_id, giver_id, receiver_id, rating, comment) VALUES
(1, 1, 2, 1, 5, 'Rahul is an outstanding peer tutor! He explained Object-Oriented principles and Java Collections with real-life examples. Very patient and helpful.');
