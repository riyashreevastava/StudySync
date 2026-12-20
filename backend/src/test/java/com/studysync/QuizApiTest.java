package com.studysync;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.studysync.dto.LoginRequestDTO;
import com.studysync.model.*;
import com.studysync.repository.*;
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
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class QuizApiTest {
    @Autowired MockMvc mvc; @Autowired ObjectMapper mapper; @Autowired AuthService auth;
    @Autowired UserRepository users; @Autowired QuizRepository quizzes; @Autowired QuizQuestionRepository questions;
    @Autowired QuizOptionRepository options; @Autowired QuizAttemptRepository attempts; @Autowired QuizAnswerRepository answers;
    User student; String token, otherToken; Quiz quiz;

    @BeforeEach void setup() {
        String suffix=UUID.randomUUID().toString();
        student=saveUser("quiz-"+suffix+"@test.local");
        User other=saveUser("quiz-other-"+suffix+"@test.local");
        token=auth.login(new LoginRequestDTO(student.getEmail(),"quiz-password-123")).getToken();
        otherToken=auth.login(new LoginRequestDTO(other.getEmail(),"quiz-password-123")).getToken();
        quiz=quizzes.findByActiveTrue().stream().filter(q->!questions.findByQuizIdOrderByQuestionOrderAsc(q.getId()).isEmpty()).findFirst().orElseThrow();
    }
    private User saveUser(String email) { return users.save(new User(email,"Quiz API Student",auth.encodePassword("quiz-password-123"),"STUDENT")); }
    private String auth() { return "Bearer "+token; }
    private JsonNode data(MvcResult r) throws Exception { return mapper.readTree(r.getResponse().getContentAsString()).get("data"); }

    @Test void quizRoutesRequireBearerAndListingDetailsStartAndScoringAreServerBacked() throws Exception {
        mvc.perform(get("/api/quizzes").header("X-Student-Id",student.getId())).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/quizzes").header("Authorization",auth())).andExpect(status().isOk()).andExpect(jsonPath("$.data[0].id").exists());
        mvc.perform(get("/api/quizzes/{id}",quiz.getId()).header("Authorization",auth())).andExpect(status().isOk()).andExpect(jsonPath("$.data.title").value(quiz.getTitle()));
        MvcResult started=mvc.perform(post("/api/quizzes/{id}/start",quiz.getId()).header("Authorization",auth()))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.questions[0].options[0].isCorrect").doesNotExist())
                .andExpect(jsonPath("$.data.questions[0].explanation").doesNotExist()).andReturn();
        long attemptId=data(started).get("attemptId").asLong();
        List<QuizQuestion> quizQuestions=questions.findByQuizIdOrderByQuestionOrderAsc(quiz.getId());
        Map<Long,Long> picks=new LinkedHashMap<>();
        for(QuizQuestion q:quizQuestions) picks.put(q.getId(),options.findByQuestionIdOrderByOptionOrderAsc(q.getId()).stream().filter(o->Boolean.TRUE.equals(o.getCorrect())).findFirst().orElseThrow().getId());
        String request=mapper.writeValueAsString(Map.of("answers",picks,"markedForReview",List.of(),"timeSpentSeconds",15));
        MvcResult submitted=mvc.perform(post("/api/quizzes/attempts/{id}/submit",attemptId).header("Authorization",auth()).contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.score").value(100)).andExpect(jsonPath("$.data.questionsReview[0].explanation").exists()).andReturn();
        assertEquals(AttemptStatus.COMPLETED,attempts.findById(attemptId).orElseThrow().getStatus());
        assertEquals(quizQuestions.size(),answers.findByAttemptId(attemptId).size());
        mvc.perform(get("/api/quizzes/attempts/{id}/results",attemptId).header("Authorization",auth())).andExpect(status().isOk()).andExpect(jsonPath("$.data.score").value(100));
        mvc.perform(get("/api/quizzes/attempts/{id}/results",attemptId).header("Authorization","Bearer "+otherToken)).andExpect(status().isForbidden());
        mvc.perform(get("/api/quizzes/history").header("Authorization",auth())).andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(1));
        mvc.perform(get("/api/quizzes/history").header("Authorization","Bearer "+otherToken)).andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(0));
        mvc.perform(post("/api/quizzes/attempts/{id}/submit",attemptId).header("Authorization",auth()).contentType(MediaType.APPLICATION_JSON).content(request)).andExpect(status().isBadRequest());
    }

    @Test void attemptCannotBeSubmittedWithForeignQuestionOptionOrChangedByAnotherStudent() throws Exception {
        List<QuizQuestion> qs=questions.findByQuizIdOrderByQuestionOrderAsc(quiz.getId());
        assertTrue(qs.size()>=2);
        MvcResult started=mvc.perform(post("/api/quizzes/{id}/start",quiz.getId()).header("Authorization",auth())).andExpect(status().isCreated()).andReturn();
        long attemptId=data(started).get("attemptId").asLong();
        Long foreignOption=options.findByQuestionIdOrderByOptionOrderAsc(qs.get(1).getId()).get(0).getId();
        String tampered=mapper.writeValueAsString(Map.of("answers",Map.of(qs.get(0).getId(),foreignOption),"markedForReview",List.of(),"timeSpentSeconds",2));
        mvc.perform(post("/api/quizzes/attempts/{id}/submit",attemptId).header("Authorization",auth()).contentType(MediaType.APPLICATION_JSON).content(tampered)).andExpect(status().isBadRequest());
        assertEquals(AttemptStatus.IN_PROGRESS,attempts.findById(attemptId).orElseThrow().getStatus());
        mvc.perform(post("/api/quizzes/attempts/{id}/save-answer",attemptId).header("Authorization","Bearer "+otherToken).contentType(MediaType.APPLICATION_JSON)
                .content("{\"questionId\":"+qs.get(0).getId()+",\"selectedOptionId\":"+options.findByQuestionIdOrderByOptionOrderAsc(qs.get(0).getId()).get(0).getId()+"}"))
                .andExpect(status().isForbidden());
    }
}
