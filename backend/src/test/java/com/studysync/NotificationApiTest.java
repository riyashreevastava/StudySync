package com.studysync;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.studysync.dto.LoginRequestDTO;
import com.studysync.model.Notification;
import com.studysync.model.User;
import com.studysync.repository.NotificationRepository;
import com.studysync.repository.UserRepository;
import com.studysync.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class NotificationApiTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private NotificationRepository notificationRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private AuthService authService;

    private User owner;
    private User other;
    private String ownerToken;
    private String otherToken;
    private Notification first;
    private Notification second;

    @BeforeEach
    void setUp() {
        String suffix = UUID.randomUUID().toString();
        owner = saveUser("owner-" + suffix + "@studysync.edu");
        other = saveUser("other-" + suffix + "@studysync.edu");
        ownerToken = authService.login(new LoginRequestDTO(owner.getEmail(), "notification-test-password")).getToken();
        otherToken = authService.login(new LoginRequestDTO(other.getEmail(), "notification-test-password")).getToken();
        first = notificationRepository.save(new Notification(owner, "Goal reminder", "Keep going", "/goals"));
        second = notificationRepository.save(new Notification(owner, "Task update", "Task done", "/tasks"));
    }

    private User saveUser(String email) {
        return userRepository.save(new User(email, "Test User", authService.encodePassword("notification-test-password"), "STUDENT"));
    }

    private String bearer(String token) { return "Bearer " + token; }

    @Test
    void markingOneReadUpdatesStatusAndUnreadCount() throws Exception {
        mockMvc.perform(patch("/api/notifications/{id}/read", first.getId())
                        .header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.read").value(true));

        mockMvc.perform(get("/api/notifications/unread-count").header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.unreadCount").value(1));
    }

    @Test
    void markAllReadClearsUnreadCountAndPersistsEveryItem() throws Exception {
        mockMvc.perform(patch("/api/notifications/read-all").header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.unreadCount").value(0));

        mockMvc.perform(get("/api/notifications").header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].read").value(true))
                .andExpect(jsonPath("$.data[1].read").value(true));
    }

    @Test
    void readStatusSurvivesASeparateRefreshRequest() throws Exception {
        mockMvc.perform(patch("/api/notifications/{id}/read", first.getId())
                        .header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk());

        var refreshed = mockMvc.perform(get("/api/notifications").header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk()).andReturn();
        var items = objectMapper.readTree(refreshed.getResponse().getContentAsString()).get("data");
        boolean firstRead = false;
        boolean secondRead = true;
        for (var item : items) {
            if (item.get("id").asLong() == first.getId()) firstRead = item.get("read").asBoolean();
            if (item.get("id").asLong() == second.getId()) secondRead = item.get("read").asBoolean();
        }
        assertTrue(firstRead);
        assertFalse(secondRead);
    }

    @Test
    void anotherUserCannotReadOrChangeOwnedNotificationAndHeadersDoNotAuthenticate() throws Exception {
        mockMvc.perform(patch("/api/notifications/{id}/read", first.getId())
                        .header("Authorization", bearer(otherToken)))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/notifications/unread-count")
                        .header("X-Student-Email", owner.getEmail())
                        .header("X-Student-Id", owner.getId()))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/notifications/unread-count").header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.unreadCount").value(2));
    }
}
