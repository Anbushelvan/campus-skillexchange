package com.campus.skill_exchange.config;

import com.campus.skill_exchange.entity.ExchangeRequest;
import com.campus.skill_exchange.entity.Feedback;
import com.campus.skill_exchange.entity.Session;
import com.campus.skill_exchange.entity.Skill;
import com.campus.skill_exchange.entity.User;
import com.campus.skill_exchange.entity.enums.MeetingType;
import com.campus.skill_exchange.entity.enums.RequestStatus;
import com.campus.skill_exchange.entity.enums.SessionStatus;
import com.campus.skill_exchange.repository.ExchangeRequestRepository;
import com.campus.skill_exchange.repository.FeedbackRepository;
import com.campus.skill_exchange.repository.SessionRepository;
import com.campus.skill_exchange.repository.SkillRepository;
import com.campus.skill_exchange.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * Automatically seeds the database with predefined skills and sample student profiles
 * if the database is initially empty. Ensures the project is 100% demo-ready upon startup.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final SkillRepository skillRepository;
    private final UserRepository userRepository;
    private final ExchangeRequestRepository exchangeRequestRepository;
    private final SessionRepository sessionRepository;
    private final FeedbackRepository feedbackRepository;

    public DataInitializer(SkillRepository skillRepository,
                           UserRepository userRepository,
                           ExchangeRequestRepository exchangeRequestRepository,
                           SessionRepository sessionRepository,
                           FeedbackRepository feedbackRepository) {
        this.skillRepository = skillRepository;
        this.userRepository = userRepository;
        this.exchangeRequestRepository = exchangeRequestRepository;
        this.sessionRepository = sessionRepository;
        this.feedbackRepository = feedbackRepository;
    }

    @Override
    public void run(String... args) {
        seedSkills();
        seedUsersAndExchanges();
    }

    private void seedSkills() {
        List<Skill> defaultSkills = Arrays.asList(
                new Skill("Java", "Programming"),
                new Skill("Python", "Programming"),
                new Skill("SQL", "Database"),
                new Skill("HTML", "Frontend"),
                new Skill("CSS", "Frontend"),
                new Skill("JavaScript", "Programming"),
                new Skill("React", "Frontend"),
                new Skill("Spring Boot", "Backend"),
                new Skill("Git", "Tools"),
                new Skill("Communication", "Soft Skills"),
                new Skill("Data Structures", "Computer Science"),
                new Skill("UI/UX", "Design"),
                new Skill("TypeScript", "Programming"),
                new Skill("Node.js", "Backend"),
                new Skill("Data Analysis", "Data"),
                new Skill("Public Speaking", "Soft Skills"),
                new Skill("Excel", "Productivity"),
                new Skill("Figma", "Design"),
                new Skill("Docker", "Tools"),
                new Skill("Machine Learning", "Data"),
                new Skill("Kotlin", "Programming"),
                new Skill("Cybersecurity", "Technology"),
                new Skill("Cloud Fundamentals", "Technology"),
                new Skill("Technical Writing", "Communication")
        );

        for (Skill skill : defaultSkills) {
            if (skillRepository.findByName(skill.getName()).isEmpty()) {
                skillRepository.save(skill);
            }
        }
    }

    private void seedUsersAndExchanges() {
        User rahul = seedUser("Rahul Sharma", "rahul@campus.edu", "Computer Science & Engineering", "3rd Year",
                "Passionate backend developer and competitive coder. Excited to help fellow students learn Java and database design.",
                new String[]{"Java", "SQL"}, new String[]{"React", "Spring Boot"});
        User priya = seedUser("Priya Patel", "priya@campus.edu", "Information Technology", "3rd Year",
                "Frontend enthusiast who loves building clean web apps with React and modern UI/UX design.",
                new String[]{"React", "JavaScript"}, new String[]{"Java", "SQL"});
        seedUser("Arun Kumar", "arun@campus.edu", "Electronics & Communication", "2nd Year",
                "Exploring Python scripting, automation, and looking forward to mastering relational databases.",
                new String[]{"Python", "Git"}, new String[]{"SQL"});

        if (exchangeRequestRepository.count() == 0) {
            Skill java = skillRepository.findByName("Java").orElseThrow();
            Skill react = skillRepository.findByName("React").orElseThrow();
            ExchangeRequest sampleRequest = new ExchangeRequest(
                    priya,
                    rahul,
                    java,
                    react,
                    "Hi Rahul! I noticed you want to learn React. I have built several projects in React and would love to exchange sessions for your Java guidance."
            );
            sampleRequest.setStatus(RequestStatus.ACCEPTED);
            sampleRequest = exchangeRequestRepository.save(sampleRequest);

            Session sampleSession = new Session(
                    sampleRequest,
                    java,
                    LocalDate.now().minusDays(3),
                    "16:00",
                    MeetingType.ONLINE,
                    "Java OOP Core: Classes, Objects, Inheritance, and Collections walkthrough via Google Meet."
            );
            sampleSession.setStatus(SessionStatus.COMPLETED);
            sampleSession = sessionRepository.save(sampleSession);

            Feedback sampleFeedback = new Feedback(
                    sampleSession,
                    priya,
                    rahul,
                    5,
                    "Rahul is an outstanding peer tutor! He explained Object-Oriented principles and Java Collections with real-life examples. Very patient and helpful."
            );
            feedbackRepository.save(sampleFeedback);
        }

        seedUser("Ananya Rao", "ananya@campus.edu", "Data Science", "2nd Year",
                "Python enthusiast exploring practical data analysis and machine learning projects.",
                new String[]{"Python", "Data Analysis"}, new String[]{"Machine Learning", "SQL"});
        seedUser("Kabir Mehta", "kabir@campus.edu", "Information Technology", "3rd Year",
                "Product-minded designer who prototypes accessible interfaces and collaborates with frontend teams.",
                new String[]{"UI/UX", "Figma"}, new String[]{"React", "TypeScript"});
        seedUser("Meera Nair", "meera@campus.edu", "Business Analytics", "3rd Year",
                "Enjoys turning spreadsheets into clear insights and is building confidence with databases.",
                new String[]{"Excel", "Data Analysis"}, new String[]{"Python", "SQL"});
        seedUser("Ishaan Das", "ishaan@campus.edu", "Computer Science & Engineering", "2nd Year",
                "A hands-on learner who can help with Git workflows and containerizing small projects.",
                new String[]{"Git", "Docker"}, new String[]{"Java", "Data Structures"});
        seedUser("Sara Khan", "sara@campus.edu", "Interaction Design", "3rd Year",
                "Design student focused on clear visual systems, usability, and confident presentations.",
                new String[]{"Figma", "Public Speaking"}, new String[]{"UI/UX", "HTML"});
        seedUser("Vikram Joshi", "vikram@campus.edu", "Computer Science & Engineering", "4th Year",
                "Backend developer sharing Spring Boot patterns while learning cloud deployment and containers.",
                new String[]{"Spring Boot", "Kotlin"}, new String[]{"Docker", "Cloud Fundamentals"});
    }

    private User seedUser(String name, String email, String department, String year, String bio,
                          String[] teachingSkillNames, String[] learningSkillNames) {
        return userRepository.findByEmail(email).orElseGet(() -> {
            User user = new User(name, email, "password123", department, year, bio);
            for (String skillName : teachingSkillNames) {
                Skill skill = skillRepository.findByName(skillName)
                        .orElseThrow(() -> new IllegalStateException("Seed skill is missing: " + skillName));
                user.addTeachingSkill(skill);
            }
            for (String skillName : learningSkillNames) {
                Skill skill = skillRepository.findByName(skillName)
                        .orElseThrow(() -> new IllegalStateException("Seed skill is missing: " + skillName));
                user.addLearningSkill(skill);
            }
            return userRepository.save(user);
        });
    }
}
