package com.studysync;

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
import java.util.UUID;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class AdminApiTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired AuthService auth;
    String studentToken, adminToken;
    Long studentId, adminId;
    @BeforeEach void setup() {
        String suffix= UUID.randomUUID().toString();
        studentId=makeUser("student-"+suffix+"@test.local","STUDENT").getId();
        studentToken=login("student-"+suffix+"@test.local");
        adminId=makeUser("admin-"+suffix+"@test.local","ADMIN").getId();
        adminToken=login("admin-"+suffix+"@test.local");
    }
    User makeUser(String email,String role) { return users.save(new User(email,"Admin Test User",auth.encodePassword("password-123"),role)); }
    String login(String email) { return auth.login(new LoginRequestDTO(email,"password-123")).getToken(); }
    String bearer(String token) { return "Bearer "+token; }

    @Test void everyAdminReadRouteRejectsUnauthenticatedAndStudentCallers() throws Exception {
        String[] routes={"overview","users","tasks","subjects","study-sessions","goals","analytics","achievements","settings","quiz-attempts","reports/export?type=summary"};
        for(String route:routes) {
            mvc.perform(get("/api/admin/"+route)).andExpect(status().isUnauthorized());
            mvc.perform(get("/api/admin/"+route).header("Authorization",bearer(studentToken))).andExpect(status().isForbidden());
        }
        mvc.perform(get("/api/admin/users").header("X-Student-Id",studentId).header("X-Student-Email","forged-admin@test.local")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/overview").header("Authorization",bearer(adminToken))).andExpect(status().isOk());
        mvc.perform(get("/api/feedback/admin").header("Authorization",bearer(studentToken))).andExpect(status().isForbidden());
        mvc.perform(get("/api/feedback/admin").header("Authorization",bearer(adminToken))).andExpect(status().isOk());
    }

    @Test void roleChangesAreAdminOnlyValidatedAndPersisted() throws Exception {
        mvc.perform(patch("/api/admin/users/{id}/role",studentId).header("Authorization",bearer(studentToken)).contentType(MediaType.APPLICATION_JSON).content("{\"role\":\"ADMIN\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(patch("/api/admin/users/{id}/role",studentId).header("Authorization",bearer(adminToken)).contentType(MediaType.APPLICATION_JSON).content("{\"role\":\"SUPERUSER\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(patch("/api/admin/users/{id}/role",studentId).header("Authorization",bearer(adminToken)).contentType(MediaType.APPLICATION_JSON).content("{\"role\":\"ADMIN\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.role").value("ADMIN"));
        org.junit.jupiter.api.Assertions.assertEquals("ADMIN",users.findById(studentId).orElseThrow().getRole());
    }

    @Test void aDemotedAdministratorCannotKeepUsingAnExistingToken() throws Exception {
        // A freshly demoted admin's token is checked against the current database role on every request.
        User target=users.findById(adminId).orElseThrow();
        String token=login(target.getEmail());
        target.setRole("STUDENT"); users.save(target);
        mvc.perform(get("/api/admin/overview").header("Authorization",bearer(token))).andExpect(status().isForbidden());
    }
}
