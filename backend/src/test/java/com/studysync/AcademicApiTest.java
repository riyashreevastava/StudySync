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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AcademicApiTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private AuthService authService;
    private String token;
    private String otherToken;

    @BeforeEach
    void setUp() {
        String suffix = UUID.randomUUID().toString();
        User user = saveUser("academic-" + suffix + "@studysync.edu");
        User other = saveUser("other-" + suffix + "@studysync.edu");
        token = authService.login(new LoginRequestDTO(user.getEmail(), "test-password-123")).getToken();
        otherToken = authService.login(new LoginRequestDTO(other.getEmail(), "test-password-123")).getToken();
    }

    private User saveUser(String email) { return userRepository.save(new User(email, "Academic Test", authService.encodePassword("test-password-123"), "STUDENT")); }
    private String auth() { return "Bearer " + token; }
    private String otherAuth() { return "Bearer " + otherToken; }
    private JsonNode data(MvcResult result) throws Exception { return objectMapper.readTree(result.getResponse().getContentAsString()).get("data"); }

    @Test
    void tasksAndSubjectsPersistAndDashboardUsesSavedRecords() throws Exception {
        MvcResult subjectResult = mockMvc.perform(post("/api/subjects").header("Authorization", auth()).contentType("application/json")
                        .content("{\"name\":\"Physics\",\"description\":\"Mechanics\",\"color\":\"#8844cc\"}"))
                .andExpect(status().isCreated()).andReturn();
        long subjectId = data(subjectResult).get("id").asLong();

        MvcResult taskResult = mockMvc.perform(post("/api/tasks").header("Authorization", auth()).contentType("application/json")
                        .content("{\"title\":\"Lab report\",\"description\":\"Write results\",\"dueDate\":\"2030-04-12\",\"priority\":\"HIGH\",\"status\":\"TODO\",\"subjectId\":" + subjectId + "}"))
                .andExpect(status().isCreated()).andReturn();
        long taskId = data(taskResult).get("id").asLong();
        assertEquals(subjectId, data(taskResult).get("subjectId").asLong());

        mockMvc.perform(put("/api/subjects/{id}", subjectId).header("Authorization", auth()).contentType("application/json")
                        .content("{\"name\":\"Physics II\",\"description\":\"Updated course\",\"color\":\"#8844cc\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(put("/api/tasks/{id}", taskId).header("Authorization", auth()).contentType("application/json")
                        .content("{\"title\":\"Revised lab report\",\"description\":\"Updated results\",\"dueDate\":\"2030-04-12\",\"priority\":\"HIGH\",\"status\":\"TODO\",\"subjectId\":" + subjectId + "}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.subjectName").value("Physics II"));

        mockMvc.perform(get("/api/tasks").header("Authorization", auth()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].title").value("Revised lab report"))
                .andExpect(jsonPath("$.data[0].dueDate").value("2030-04-12"));
        mockMvc.perform(get("/api/dashboard").header("Authorization", auth()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.totalTasks").value(1))
                .andExpect(jsonPath("$.data.pendingTasks").value(1)).andExpect(jsonPath("$.data.subjectCount").value(1));
        mockMvc.perform(delete("/api/subjects/{id}", subjectId).header("Authorization", auth()))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/api/tasks/{id}/status", taskId).header("Authorization", auth()).contentType("application/json").content("{\"status\":\"COMPLETED\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("COMPLETED"));
        mockMvc.perform(get("/api/dashboard").header("Authorization", auth()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.completedTasks").value(1)).andExpect(jsonPath("$.data.pendingTasks").value(0));
        mockMvc.perform(delete("/api/tasks/{id}", taskId).header("Authorization", auth())).andExpect(status().isOk());
        mockMvc.perform(delete("/api/subjects/{id}", subjectId).header("Authorization", auth())).andExpect(status().isOk());
    }

    @Test
    void timerPersistsPauseResumeStopOnceAndPreventsConcurrentActiveSessions() throws Exception {
        MvcResult subjectResult = mockMvc.perform(post("/api/subjects").header("Authorization", auth()).contentType("application/json").content("{\"name\":\"Chemistry\"}"))
                .andExpect(status().isCreated()).andReturn();
        long subjectId = data(subjectResult).get("id").asLong();
        MvcResult start = mockMvc.perform(post("/api/study-sessions/start").header("Authorization", auth()).contentType("application/json").content("{\"subjectId\":" + subjectId + "}"))
                .andExpect(status().isCreated()).andReturn();
        long sessionId = data(start).get("id").asLong();
        mockMvc.perform(post("/api/study-sessions/start").header("Authorization", auth()).contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/study-sessions/{id}/pause", sessionId).header("Authorization", auth())).andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("PAUSED"));
        Thread.sleep(1100);
        mockMvc.perform(post("/api/study-sessions/{id}/resume", sessionId).header("Authorization", auth())).andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("ACTIVE"));
        Thread.sleep(1100);
        MvcResult stopped = mockMvc.perform(post("/api/study-sessions/{id}/stop", sessionId).header("Authorization", auth())).andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("COMPLETED")).andReturn();
        assertTrue(data(stopped).get("durationSeconds").asLong() >= 1);
        assertNotNull(data(stopped).get("startedAt"));
        assertNotNull(data(stopped).get("endedAt"));
        mockMvc.perform(post("/api/study-sessions/{id}/stop", sessionId).header("Authorization", auth()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.id").value(sessionId));
        mockMvc.perform(get("/api/study-sessions").header("Authorization", auth()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].subjectId").value(subjectId)).andExpect(jsonPath("$.data[0].status").value("COMPLETED"));
    }

    @Test
    void goalsProgressAndCompletionPersistAndAreOwnerScoped() throws Exception {
        MvcResult goalResult = mockMvc.perform(post("/api/goals").header("Authorization", auth()).contentType("application/json")
                        .content("{\"title\":\"Study calculus\",\"dueDate\":\"2030-05-01\",\"progress\":20}"))
                .andExpect(status().isCreated()).andReturn();
        long goalId = data(goalResult).get("id").asLong();
        mockMvc.perform(put("/api/goals/{id}", goalId).header("Authorization", auth()).contentType("application/json")
                        .content("{\"title\":\"Study calculus II\",\"dueDate\":\"2030-05-01\",\"progress\":25}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.title").value("Study calculus II"));
        mockMvc.perform(patch("/api/goals/{id}/progress?value=65", goalId).header("Authorization", auth()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.progress").value(65));
        mockMvc.perform(patch("/api/goals/{id}/complete", goalId).header("Authorization", auth()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.completed").value(true)).andExpect(jsonPath("$.data.progress").value(100));
        mockMvc.perform(get("/api/dashboard").header("Authorization", auth()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.activeGoals").value(0)).andExpect(jsonPath("$.data.completedGoals").value(1));
        mockMvc.perform(patch("/api/goals/{id}/progress?value=150", goalId).header("Authorization", auth())).andExpect(status().isBadRequest());
        mockMvc.perform(delete("/api/goals/{id}", goalId).header("Authorization", otherAuth())).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/goals").header("Authorization", auth())).andExpect(status().isOk()).andExpect(jsonPath("$.data[0].progress").value(100));
        mockMvc.perform(delete("/api/goals/{id}", goalId).header("Authorization", auth())).andExpect(status().isOk());
    }

    @Test
    void taskCannotBeChangedByAnotherUser() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/tasks").header("Authorization", auth()).contentType("application/json").content("{\"title\":\"Private task\"}"))
                .andExpect(status().isCreated()).andReturn();
        long id = data(created).get("id").asLong();
        mockMvc.perform(delete("/api/tasks/{id}", id).header("Authorization", otherAuth())).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/tasks").header("Authorization", auth())).andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(1));
    }
}
