package com.studysync;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.studysync.dto.LoginRequestDTO;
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
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class InsightsApiTest {
    @Autowired MockMvc mvc; @Autowired UserRepository users; @Autowired AuthService auth; @Autowired ObjectMapper mapper;
    String userToken, otherToken, adminToken;
    @BeforeEach void setup() {
        String suffix=UUID.randomUUID().toString();
        userToken=login("insights-"+suffix+"@test.local","STUDENT");
        otherToken=login("other-"+suffix+"@test.local","STUDENT");
        adminToken=login("admin-"+suffix+"@test.local","ADMIN");
    }
    String login(String email,String role) { User u=users.save(new User(email,"Test User",auth.encodePassword("password-123"),role)); return auth.login(new LoginRequestDTO(u.getEmail(),"password-123")).getToken(); }
    String bearer(String token) { return "Bearer "+token; }
    JsonNode data(MvcResult r) throws Exception { return mapper.readTree(r.getResponse().getContentAsString()).get("data"); }

    @Test void profileSettingsAnalyticsReportsAndAwardsUsePersistedAuthenticatedData() throws Exception {
        mvc.perform(get("/api/profile").header("Authorization",bearer(userToken))).andExpect(status().isOk()).andExpect(jsonPath("$.data.email").exists());
        mvc.perform(put("/api/profile").header("Authorization",bearer(userToken)).contentType(MediaType.APPLICATION_JSON).content("{\"fullName\":\"Updated Student\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.fullName").value("Updated Student"));
        mvc.perform(put("/api/settings").header("Authorization",bearer(userToken)).contentType(MediaType.APPLICATION_JSON).content("{\"dailyStudyGoalMinutes\":90,\"weekStartsOn\":\"SUNDAY\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.dailyStudyGoalMinutes").value(90));
        mvc.perform(get("/api/settings").header("Authorization",bearer(userToken))).andExpect(status().isOk()).andExpect(jsonPath("$.data.weekStartsOn").value("SUNDAY"));
        mvc.perform(put("/api/settings").header("Authorization",bearer(userToken)).contentType(MediaType.APPLICATION_JSON).content("{\"dailyStudyGoalMinutes\":1,\"weekStartsOn\":\"FRIDAY\"}"))
                .andExpect(status().isBadRequest());
        MvcResult subject=mvc.perform(post("/api/subjects").header("Authorization",bearer(userToken)).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Analytics Subject\"}"))
                .andExpect(status().isCreated()).andReturn(); long subjectId=data(subject).get("id").asLong();
        mvc.perform(post("/api/tasks").header("Authorization",bearer(userToken)).contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Saved task\",\"status\":\"TODO\",\"subjectId\":"+subjectId+"}"))
                .andExpect(status().isCreated());
        String date=java.time.LocalDate.now().toString();
        mvc.perform(get("/api/analytics").param("from",date).param("to",date).param("subjectId",Long.toString(subjectId)).header("Authorization",bearer(userToken)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.tasksCreated").value(1)).andExpect(jsonPath("$.data.subjectName").value("Analytics Subject"));
        mvc.perform(get("/api/reports/data").param("type","TASKS").param("from",date).param("to",date).header("Authorization",bearer(userToken)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.rows[0].title").value("Saved task"));
        mvc.perform(get("/api/reports/export").param("type","TASKS").param("from",date).param("to",date).header("Authorization",bearer(userToken)))
                .andExpect(status().isOk()).andExpect(header().string("Content-Disposition",org.hamcrest.Matchers.containsString("attachment")));
        mvc.perform(get("/api/achievements").header("Authorization",bearer(userToken))).andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(7));
        mvc.perform(get("/api/achievements").header("Authorization",bearer(userToken))).andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(7));
        mvc.perform(get("/api/analytics").header("Authorization",bearer(otherToken))).andExpect(status().isOk()).andExpect(jsonPath("$.data.tasksCreated").value(0));
    }

    @Test void feedbackIsPersistentUserScopedAndAdminManaged() throws Exception {
        MvcResult submitted=mvc.perform(post("/api/feedback").header("Authorization",bearer(userToken)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"category\":\"BUG\",\"subject\":\"Calendar issue\",\"message\":\"Date selection fails\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("OPEN")).andReturn();
        long id=data(submitted).get("id").asLong();
        mvc.perform(get("/api/feedback").header("Authorization",bearer(otherToken))).andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(0));
        mvc.perform(get("/api/feedback/admin").header("Authorization",bearer(userToken))).andExpect(status().isForbidden());
        mvc.perform(get("/api/feedback/admin").header("Authorization",bearer(adminToken))).andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(1));
        mvc.perform(patch("/api/feedback/admin/{id}",id).header("Authorization",bearer(adminToken)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"RESOLVED\",\"adminResponse\":\"Fixed\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("RESOLVED"));
        mvc.perform(get("/api/feedback").header("Authorization",bearer(userToken))).andExpect(status().isOk()).andExpect(jsonPath("$.data[0].adminResponse").value("Fixed"));
    }
}
