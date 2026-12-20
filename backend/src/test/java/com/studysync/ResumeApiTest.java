package com.studysync;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import com.studysync.dto.*;
import com.studysync.model.User;
import com.studysync.repository.ResumeRepository;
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
import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class ResumeApiTest {
    @Autowired MockMvc mvc; @Autowired ObjectMapper mapper; @Autowired AuthService auth;
    @Autowired UserRepository users; @Autowired ResumeRepository resumes;
    User owner; String ownerToken; Long otherId; String otherToken;
    @BeforeEach void setup() {
        String suffix=UUID.randomUUID().toString();
        owner=saveUser("resume-owner-"+suffix+"@test.local");
        User other=saveUser("resume-other-"+suffix+"@test.local"); otherId=other.getId();
        ownerToken=auth.login(new LoginRequestDTO(owner.getEmail(),"resume-password-123")).getToken();
        otherToken=auth.login(new LoginRequestDTO(other.getEmail(),"resume-password-123")).getToken();
    }
    private User saveUser(String email) { return users.save(new User(email,"Resume User",auth.encodePassword("resume-password-123"),"STUDENT")); }
    private String ownerAuth() { return "Bearer "+ownerToken; }
    private String otherAuth() { return "Bearer "+otherToken; }
    private JsonNode data(MvcResult result) throws Exception { return mapper.readTree(result.getResponse().getContentAsString()).get("data"); }
    private ResumeDTO sample(String template) {
        ResumeDTO dto=new ResumeDTO(); dto.setTitle("Backend Engineer CV"); dto.setTemplateId(template); dto.setTargetRole("Java Developer");
        dto.setPersonalInfo(new PersonalInfoDTO("Avery Student","Software Engineer","avery@example.test","555-0101","Boston","https://linkedin.test/avery","https://github.test/avery","https://avery.test"));
        dto.setSummary("Computer science student focused on reliable backend services.");
        dto.setEducation(List.of(new EducationItemDTO("edu-1","BSc Computer Science","North College","Boston","2022","2026","3.9","Dean's list")));
        dto.setTechnicalSkills(new TechnicalSkillsDTO(List.of("Java"),List.of("Spring Boot"),List.of("Git"),List.of("MySQL")));
        dto.setSoftSkills(List.of("Collaboration"));
        dto.setProjects(List.of(new ProjectItemDTO("proj-1","StudySync","React, Spring","https://github.test/project","2025","2026",List.of("Built study tools"))));
        dto.setExperience(List.of(new ExperienceItemDTO("exp-1","Intern","Example Co","Boston","2025","2025",false,List.of("Delivered API features"))));
        dto.setCertifications(List.of(new CertificationItemDTO("cert-1","Cloud Practitioner","Cloud Org","2025","https://cert.test")));
        dto.setAchievements(List.of("University hackathon finalist"));
        return dto;
    }

    @Test void createEditDuplicateDeletePersistAllSectionsAndExportReadablePdf() throws Exception {
        ResumeDTO dto=sample("modern-blue");
        MvcResult created=mvc.perform(post("/api/resumes").header("Authorization",ownerAuth()).contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(dto)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.id").isNumber()).andReturn();
        long id=data(created).get("id").asLong();
        assertTrue(resumes.existsByIdAndUserId(id,owner.getId()));
        MvcResult fetched=mvc.perform(get("/api/resumes/{id}",id).header("Authorization",ownerAuth())).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.personalInfo.fullName").value("Avery Student"))
                .andExpect(jsonPath("$.data.education[0].degree").value("BSc Computer Science"))
                .andExpect(jsonPath("$.data.technicalSkills.languages[0]").value("Java"))
                .andExpect(jsonPath("$.data.projects[0].title").value("StudySync"))
                .andExpect(jsonPath("$.data.experience[0].role").value("Intern"))
                .andExpect(jsonPath("$.data.certifications[0].name").value("Cloud Practitioner"))
                .andExpect(jsonPath("$.data.achievements[0]").value("University hackathon finalist")).andReturn();
        assertEquals("Backend Engineer CV",data(fetched).get("title").asText());

        ResumeDTO updated=mapper.treeToValue(data(fetched),ResumeDTO.class); updated.setTitle("Updated Backend CV");
        for(String template:List.of("minimal-professional","student-fresher","modern-blue")) {
            updated.setTemplateId(template);
            mvc.perform(put("/api/resumes/{id}",id).header("Authorization",ownerAuth()).contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(updated)))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.data.templateId").value(template));
        }
        MvcResult duplicated=mvc.perform(post("/api/resumes/{id}/duplicate",id).header("Authorization",ownerAuth()))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.title").value("Updated Backend CV (Copy)"))
                .andExpect(jsonPath("$.data.achievements[0]").value("University hackathon finalist")).andReturn();
        long copyId=data(duplicated).get("id").asLong();
        assertTrue(resumes.existsByIdAndUserId(copyId,owner.getId()));

        MvcResult pdf=mvc.perform(get("/api/resumes/{id}/pdf",id).header("Authorization",ownerAuth()))
                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string("Content-Disposition",org.hamcrest.Matchers.containsString("attachment"))).andReturn();
        byte[] pdfBytes=pdf.getResponse().getContentAsByteArray();
        assertTrue(pdfBytes.length>500); assertEquals("%PDF-",new String(pdfBytes,0,5));
        PdfReader reader=new PdfReader(new ByteArrayInputStream(pdfBytes));
        String pdfText=new PdfTextExtractor(reader).getTextFromPage(1).replaceAll("\\s+", " "); reader.close();
        assertTrue(pdfText.contains("Avery Student")); assertTrue(pdfText.contains("BSc Computer Science"));

        // A new authenticated token still retrieves the same database record.
        String refreshedToken=auth.login(new LoginRequestDTO(owner.getEmail(),"resume-password-123")).getToken();
        mvc.perform(get("/api/resumes/{id}",id).header("Authorization","Bearer "+refreshedToken)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("Updated Backend CV"));
        mvc.perform(delete("/api/resumes/{id}",copyId).header("Authorization",ownerAuth())).andExpect(status().isOk());
        mvc.perform(delete("/api/resumes/{id}",id).header("Authorization",ownerAuth())).andExpect(status().isOk());
        assertFalse(resumes.existsById(id));
    }

    @Test void resumeRoutesRequireBearerAndEveryOperationEnforcesOwner() throws Exception {
        MvcResult created=mvc.perform(post("/api/resumes").header("Authorization",ownerAuth()).contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(sample("student-fresher"))))
                .andExpect(status().isCreated()).andReturn(); long id=data(created).get("id").asLong();
        mvc.perform(get("/api/resumes").header("X-Student-Id",owner.getId())).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/resumes").header("Authorization",otherAuth()).header("X-Student-Id",owner.getId())).andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(0));
        mvc.perform(get("/api/resumes/{id}",id).header("Authorization",otherAuth())).andExpect(status().isForbidden());
        mvc.perform(put("/api/resumes/{id}",id).header("Authorization",otherAuth()).contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(sample("modern-blue")))).andExpect(status().isForbidden());
        mvc.perform(post("/api/resumes/{id}/duplicate",id).header("Authorization",otherAuth())).andExpect(status().isForbidden());
        mvc.perform(delete("/api/resumes/{id}",id).header("Authorization",otherAuth())).andExpect(status().isForbidden());
        mvc.perform(get("/api/resumes/{id}/pdf",id).header("Authorization",otherAuth())).andExpect(status().isForbidden());
        assertTrue(resumes.existsByIdAndUserId(id,owner.getId()));
    }
}
