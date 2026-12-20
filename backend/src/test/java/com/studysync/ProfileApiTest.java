package com.studysync;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.studysync.dto.*;
import com.studysync.model.User;
import com.studysync.repository.UserRepository;
import com.studysync.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProfileApiTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired AuthService auth;
    @Autowired UserRepository users;

    User student1;
    String token1;
    User student2;
    String token2;

    @BeforeEach
    void setup() {
        String s1 = UUID.randomUUID().toString();
        student1 = users.save(new User("profile1-" + s1 + "@studysync.edu", "Student One", auth.encodePassword("pass123"), "STUDENT"));
        token1 = auth.login(new LoginRequestDTO(student1.getEmail(), "pass123")).getToken();

        String s2 = UUID.randomUUID().toString();
        student2 = users.save(new User("profile2-" + s2 + "@studysync.edu", "Student Two", auth.encodePassword("pass123"), "STUDENT"));
        token2 = auth.login(new LoginRequestDTO(student2.getEmail(), "pass123")).getToken();
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    private JsonNode data(MvcResult result) throws Exception {
        return mapper.readTree(result.getResponse().getContentAsString()).get("data");
    }

    @Test
    void testGetAndUpdateCompleteStudentProfileAndAutoFillResume() throws Exception {
        // 1. Initially profile has student's name and email
        MvcResult res1 = mvc.perform(get("/api/profile").header("Authorization", bearer(token1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fullName").value("Student One"))
                .andExpect(jsonPath("$.data.email").value(student1.getEmail()))
                .andReturn();
        assertNotNull(data(res1));

        // 2. Update all sections of Student Profile
        ProfileUpdateDTO update = new ProfileUpdateDTO();
        update.setFullName("Aarav Mehta");
        update.setHeadline("Full Stack Engineer & Cloud Architect");
        update.setPhone("+91 9988776655");
        update.setLocation("Mumbai, India");
        update.setCareerObjective("To architect scalable distributed systems in high-growth environments.");
        update.setProfessionalSummary("Dedicated software engineering student with expertise in Java, Spring Boot, React, and AWS.");
        update.setLinkedin("https://linkedin.com/in/aaravmehta");
        update.setGithub("https://github.com/aaravmehta");
        update.setPortfolio("https://aaravmehta.dev");

        // Education
        EducationItemDTO edu = new EducationItemDTO(
                "edu-1",
                "B.Tech in Computer Science",
                "IIT Bombay",
                "Computer Science & Engineering",
                "Final Year / 8th Sem",
                "Mumbai",
                "2022",
                "2026",
                "9.4 CGPA",
                "Algorithms, Distributed Systems, Database Internals"
        );
        update.setEducation(List.of(edu));

        // Skills
        TechnicalSkillsDTO tech = new TechnicalSkillsDTO(
                List.of("Java", "TypeScript", "Python"),
                List.of("Spring Boot", "React", "Next.js"),
                List.of("Docker", "Kubernetes", "Git"),
                List.of("PostgreSQL", "MySQL", "Redis"),
                List.of("Kafka", "GraphQL")
        );
        update.setTechnicalSkills(tech);
        update.setSoftSkills(List.of("Leadership", "Communication", "Problem Solving"));

        // Projects
        ProjectItemDTO proj = new ProjectItemDTO(
                "proj-1",
                "Distributed Event Broker",
                "Java, Spring Boot, Netty, Redis",
                "https://github.com/aaravmehta/event-broker",
                "Jan 2026",
                "Present",
                List.of("Designed a low-latency pub-sub broker handling 50k msgs/sec.")
        );
        proj.setDescription("High throughput publish-subscribe message broker.");
        proj.setProblemStatement("Existing cloud queues introduced high latency under burst loads.");
        proj.setRole("Principal Author");
        proj.setLiveDemoUrl("https://broker-demo.aaravmehta.dev");
        update.setProjects(List.of(proj));

        // Experience
        ExperienceItemDTO exp = new ExperienceItemDTO(
                "exp-1",
                "Backend Engineering Intern",
                "HyperScale Tech",
                "Bengaluru",
                "May 2025",
                "Jul 2025",
                false,
                List.of("Implemented Redis caching tier reducing latency by 40%.")
        );
        update.setExperience(List.of(exp));

        // Certifications
        CertificationItemDTO cert = new CertificationItemDTO(
                "cert-1",
                "AWS Solutions Architect Associate",
                "Amazon Web Services",
                "Aug 2025",
                "AWS-SAA-10023",
                "https://aws.cert/verify"
        );
        update.setCertifications(List.of(cert));

        // Achievements
        ProfileAchievementDTO ach = new ProfileAchievementDTO(
                "ach-1",
                "1st Place - Inter-University Hackathon",
                "Hackathon",
                "TechFest",
                "Feb 2026",
                "Built an automated disaster response dispatcher."
        );
        update.setAchievements(List.of(ach));

        // Send PUT /api/profile
        MvcResult res2 = mvc.perform(put("/api/profile")
                .header("Authorization", bearer(token1))
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fullName").value("Aarav Mehta"))
                .andExpect(jsonPath("$.data.headline").value("Full Stack Engineer & Cloud Architect"))
                .andExpect(jsonPath("$.data.education[0].institution").value("IIT Bombay"))
                .andExpect(jsonPath("$.data.education[0].branch").value("Computer Science & Engineering"))
                .andExpect(jsonPath("$.data.technicalSkills.languages[0]").value("Java"))
                .andExpect(jsonPath("$.data.projects[0].title").value("Distributed Event Broker"))
                .andExpect(jsonPath("$.data.projects[0].role").value("Principal Author"))
                .andExpect(jsonPath("$.data.certifications[0].credentialId").value("AWS-SAA-10023"))
                .andExpect(jsonPath("$.data.achievements[0].title").value("1st Place - Inter-University Hackathon"))
                .andReturn();
        assertNotNull(data(res2));

        // 3. Verify Auto-Fill from Profile via /api/resumes/from-profile
        MvcResult res3 = mvc.perform(get("/api/resumes/from-profile?template=minimal-professional")
                .header("Authorization", bearer(token1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.personalInfo.fullName").value("Aarav Mehta"))
                .andExpect(jsonPath("$.data.personalInfo.title").value("Full Stack Engineer & Cloud Architect"))
                .andExpect(jsonPath("$.data.personalInfo.linkedin").value("https://linkedin.com/in/aaravmehta"))
                .andExpect(jsonPath("$.data.education[0].institution").value("IIT Bombay"))
                .andExpect(jsonPath("$.data.technicalSkills.languages[0]").value("Java"))
                .andExpect(jsonPath("$.data.projects[0].title").value("Distributed Event Broker"))
                .andExpect(jsonPath("$.data.achievements[0]").value(org.hamcrest.Matchers.containsString("Inter-University Hackathon")))
                .andReturn();
        assertNotNull(data(res3));

        // 4. Verify Student Isolation: student2 cannot see student1's profile
        mvc.perform(get("/api/profile").header("Authorization", bearer(token2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fullName").value("Student Two"))
                .andExpect(jsonPath("$.data.email").value(student2.getEmail()))
                .andExpect(jsonPath("$.data.headline").doesNotExist());
    }
}
