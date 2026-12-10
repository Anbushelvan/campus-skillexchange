package com.campus.skill_exchange;

import com.campus.skill_exchange.dto.SkillMatchDto;
import com.campus.skill_exchange.config.DataInitializer;
import com.campus.skill_exchange.entity.Skill;
import com.campus.skill_exchange.entity.User;
import com.campus.skill_exchange.repository.ExchangeRequestRepository;
import com.campus.skill_exchange.repository.SkillRepository;
import com.campus.skill_exchange.repository.UserRepository;
import com.campus.skill_exchange.service.SkillMatchService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CampusSkillExchangeApplicationTests {

    @Autowired
    private SkillMatchService skillMatchService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private ExchangeRequestRepository exchangeRequestRepository;

    @Autowired
    private DataInitializer dataInitializer;

    @Test
    @DisplayName("Verify Spring Application Context Loads")
    void contextLoads() {
        assertNotNull(skillMatchService, "SkillMatchService should be loaded into context");
        assertNotNull(userRepository, "UserRepository should be loaded into context");
        assertNotNull(skillRepository, "SkillRepository should be loaded into context");
    }

    @Test
    @DisplayName("Verify Predefined Catalog Contains Default Skills")
    void testCatalogSkillsSeeded() {
        assertTrue(skillRepository.count() >= 24, "Skill catalog should contain the expanded predefined catalog");
        assertTrue(skillRepository.findByName("Java").isPresent());
        assertTrue(skillRepository.findByName("React").isPresent());
        assertTrue(skillRepository.findByName("SQL").isPresent());
        assertTrue(skillRepository.findByName("Data Analysis").isPresent());
        assertTrue(userRepository.count() >= 9, "Peer directory should contain the expanded sample profiles");
        assertTrue(userRepository.findByEmail("ananya@campus.edu").isPresent());
    }

    @Test
    @DisplayName("Verify Mutual Skill Matching Algorithm: Rahul (Java->React) and Priya (React->Java)")
    void testMutualSkillMatching() {
        User rahul = userRepository.findByEmail("rahul@campus.edu").orElse(null);
        assertNotNull(rahul, "Rahul Sharma should be seeded");

        List<SkillMatchDto> matchesForRahul = skillMatchService.findMatchesForUser(rahul.getId());
        assertFalse(matchesForRahul.isEmpty(), "Rahul should have at least one skill match");

        // First match should be Priya with isMutual = true
        SkillMatchDto topMatch = matchesForRahul.get(0);
        assertEquals("Priya Patel", topMatch.getPartner().getName());
        assertTrue(topMatch.isMutual(), "Rahul and Priya should have a mutual 2-way match");
        assertEquals("React", topMatch.getPartnerTeachesSkill().getName(), "Priya teaches React to Rahul");
        assertEquals("Java", topMatch.getPartnerWantsSkill().getName(), "Rahul teaches Java to Priya");
    }

    @Test
    @DisplayName("Verify One-Way Skill Matching: Arun (Python->SQL) finds Rahul who teaches SQL")
    void testOneWaySkillMatching() {
        User arun = userRepository.findByEmail("arun@campus.edu").orElse(null);
        assertNotNull(arun, "Arun Kumar should be seeded");

        List<SkillMatchDto> matchesForArun = skillMatchService.findMatchesForUser(arun.getId());
        assertFalse(matchesForArun.isEmpty(), "Arun should find partners teaching SQL");

        boolean foundRahul = matchesForArun.stream()
                .anyMatch(m -> m.getPartner().getName().equals("Rahul Sharma") &&
                               m.getPartnerTeachesSkill().getName().equals("SQL") &&
                               !m.isMutual());

        assertTrue(foundRahul, "Arun should have a one-way match with Rahul for SQL");
    }

    @Test
    @DisplayName("Verify sample data seeding is safe to run more than once")
    void testSeedDataIsIdempotent() {
        long skillCount = skillRepository.count();
        long userCount = userRepository.count();
        long requestCount = exchangeRequestRepository.count();

        dataInitializer.run();

        assertEquals(skillCount, skillRepository.count());
        assertEquals(userCount, userRepository.count());
        assertEquals(requestCount, exchangeRequestRepository.count());
    }
}
