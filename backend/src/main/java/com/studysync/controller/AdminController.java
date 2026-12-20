package com.studysync.controller;

import com.studysync.dto.ApiResponse;
import com.studysync.model.*;
import com.studysync.repository.*;
import com.studysync.service.AdminAuthorizationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@Validated
public class AdminController {
    private final AdminAuthorizationService authorization;
    private final UserRepository users;
    private final StudyTaskRepository tasks;
    private final StudySessionRepository sessions;
    private final SubjectRepository subjects;
    private final StudyGoalRepository goals;
    private final QuizAttemptRepository attempts;
    private final AchievementRepository achievements;
    private final FeedbackRepository feedback;
    private final UserSettingsRepository settings;

    public AdminController(AdminAuthorizationService authorization, UserRepository users,
                           StudyTaskRepository tasks, StudySessionRepository sessions,
                           SubjectRepository subjects, StudyGoalRepository goals,
                           QuizAttemptRepository attempts, AchievementRepository achievements,
                           FeedbackRepository feedback, UserSettingsRepository settings) {
        this.authorization=authorization; this.users=users; this.tasks=tasks; this.sessions=sessions;
        this.subjects=subjects; this.goals=goals; this.attempts=attempts; this.achievements=achievements;
        this.feedback=feedback; this.settings=settings;
    }

    private void admin(String auth) { authorization.requireAdmin(auth); }
    private Map<String,Object> row(Object... pairs) { Map<String,Object> m=new LinkedHashMap<>(); for(int i=0;i<pairs.length;i+=2)m.put((String)pairs[i],pairs[i+1]); return m; }

    @GetMapping("/overview") public ApiResponse<Map<String,Object>> overview(@RequestHeader(value="Authorization", required=false) String auth) {
        admin(auth);
        List<User> us=users.findAll(); List<StudyTask> ts=tasks.findAll(); List<StudySession> ss=sessions.findAll();
        List<StudyGoal> gs=goals.findAll(); List<QuizAttempt> qs=attempts.findAll();
        return ApiResponse.success("Admin overview loaded.", row("users",us.size(),"students",us.stream().filter(u->"STUDENT".equalsIgnoreCase(u.getRole())).count(),"tasks",ts.size(),"completedTasks",ts.stream().filter(t->"COMPLETED".equalsIgnoreCase(t.getStatus())).count(),"subjects",subjects.count(),"sessions",ss.size(),"goals",gs.size(),"completedGoals",gs.stream().filter(StudyGoal::isCompleted).count(),"quizAttempts",qs.size(),"feedback",feedback.count(),"achievements",achievements.count(),"settings",settings.count()));
    }

    @GetMapping("/users") public ApiResponse<List<Map<String,Object>>> userList(@RequestHeader(value="Authorization", required=false) String auth) {
        admin(auth); return ApiResponse.success("Users loaded.",users.findAll().stream().map(u->row("id",u.getId(),"fullName",u.getFullName(),"email",u.getEmail(),"role",u.getRole(),"createdAt",u.getCreatedAt())).toList());
    }

    public record RoleRequest(@NotBlank @Pattern(regexp="(?i)STUDENT|ADMIN") String role) {}
    @PatchMapping("/users/{id}/role") @Transactional
    public ApiResponse<Map<String,Object>> changeRole(@RequestHeader(value="Authorization", required=false) String auth,@PathVariable Long id,@Valid @RequestBody RoleRequest request) {
        User actor=authorization.requireAdmin(auth); User target=users.findByIdForUpdate(id).orElseThrow(()->new NoSuchElementException("User not found."));
        String role=request.role().toUpperCase(Locale.ROOT);
        if("ADMIN".equalsIgnoreCase(target.getRole()) && "STUDENT".equals(role)) {
            long adminCount=users.findAll().stream().filter(u->"ADMIN".equalsIgnoreCase(u.getRole())).count();
            if(adminCount<=1) throw new ResponseStatusException(HttpStatus.CONFLICT,"The last administrator cannot be demoted.");
        }
        target.setRole(role); users.save(target);
        return ApiResponse.success("User role updated.",row("id",target.getId(),"role",target.getRole(),"updatedBy",actor.getId()));
    }

    @GetMapping("/tasks") public ApiResponse<List<Map<String,Object>>> taskList(@RequestHeader(value="Authorization", required=false) String auth) {
        admin(auth); return ApiResponse.success("Tasks loaded.",tasks.findAll().stream().map(t->row("id",t.getId(),"title",t.getTitle(),"status",t.getStatus(),"priority",t.getPriority(),"dueDate",t.getDueDate(),"subject",t.getSubject()==null?null:t.getSubject().getName(),"owner",t.getUser().getFullName(),"email",t.getUser().getEmail(),"createdAt",t.getCreatedAt())).toList());
    }
    @GetMapping("/subjects") public ApiResponse<List<Map<String,Object>>> subjectList(@RequestHeader(value="Authorization", required=false) String auth) {
        admin(auth); return ApiResponse.success("Subjects loaded.",subjects.findAll().stream().map(s->row("id",s.getId(),"name",s.getName(),"description",s.getDescription(),"color",s.getColor(),"owner",s.getUser().getFullName(),"email",s.getUser().getEmail(),"createdAt",s.getCreatedAt())).toList());
    }
    @GetMapping("/study-sessions") public ApiResponse<List<Map<String,Object>>> sessionList(@RequestHeader(value="Authorization", required=false) String auth) {
        admin(auth); return ApiResponse.success("Study sessions loaded.",sessions.findAll().stream().map(s->row("id",s.getId(),"status",s.getStatus(),"startedAt",s.getStartedAt(),"endedAt",s.getEndedAt(),"durationSeconds",s.getDurationSeconds(),"subject",s.getSubject()==null?null:s.getSubject().getName(),"owner",s.getUser().getFullName(),"email",s.getUser().getEmail())).toList());
    }
    @GetMapping("/goals") public ApiResponse<List<Map<String,Object>>> goalList(@RequestHeader(value="Authorization", required=false) String auth) {
        admin(auth); return ApiResponse.success("Goals loaded.",goals.findAll().stream().map(g->row("id",g.getId(),"title",g.getTitle(),"progress",g.getProgress(),"completed",g.isCompleted(),"dueDate",g.getDueDate(),"subject",g.getSubject()==null?null:g.getSubject().getName(),"owner",g.getUser().getFullName(),"email",g.getUser().getEmail())).toList());
    }
    @GetMapping("/analytics") public ApiResponse<Map<String,Object>> analytics(@RequestHeader(value="Authorization", required=false) String auth) {
        admin(auth); List<User> us=users.findAll(); List<StudySession> ss=sessions.findAll(); List<StudyTask> ts=tasks.findAll(); List<QuizAttempt> qs=attempts.findAll();
        return ApiResponse.success("Analytics loaded.",row("users",us.size(),"activeStudents",ss.stream().map(s->s.getUser().getId()).distinct().count(),"studyMinutes",ss.stream().mapToLong(StudySession::getDurationSeconds).sum()/60,"tasksCompleted",ts.stream().filter(t->"COMPLETED".equalsIgnoreCase(t.getStatus())).count(),"quizAttempts",qs.size(),"completedQuizzes",qs.stream().filter(q->q.getSubmissionTime()!=null).count()));
    }
    @GetMapping("/achievements") public ApiResponse<List<Map<String,Object>>> achievementList(@RequestHeader(value="Authorization", required=false) String auth) {
        admin(auth); return ApiResponse.success("Achievements loaded.",achievements.findAll().stream().map(a->row("id",a.getId(),"code",a.getCode(),"title",a.getTitle(),"description",a.getDescription(),"unlockedAt",a.getUnlockedAt(),"owner",a.getUser().getFullName(),"email",a.getUser().getEmail())).toList());
    }
    @GetMapping("/settings") public ApiResponse<List<Map<String,Object>>> settingsList(@RequestHeader(value="Authorization", required=false) String auth) {
        admin(auth); return ApiResponse.success("Settings loaded.",settings.findAll().stream().map(s->row("id",s.getId(),"dailyStudyGoalMinutes",s.getDailyStudyGoalMinutes(),"weekStartsOn",s.getWeekStartsOn(),"updatedAt",s.getUpdatedAt(),"owner",s.getUser().getFullName(),"email",s.getUser().getEmail())).toList());
    }
    @GetMapping("/quiz-attempts") public ApiResponse<List<Map<String,Object>>> quizAttempts(@RequestHeader(value="Authorization", required=false) String auth) {
        admin(auth); return ApiResponse.success("Quiz attempts loaded.",attempts.findAll().stream().map(a->row("id",a.getId(),"studentName",a.getStudentName(),"studentEmail",a.getStudentEmail(),"quiz",a.getQuiz().getTitle(),"status",a.getStatus(),"score",a.getScore(),"totalQuestions",a.getTotalQuestions(),"startedAt",a.getStartTime(),"submittedAt",a.getSubmissionTime())).toList());
    }

    @GetMapping(value="/reports/export", produces="text/csv") public ResponseEntity<byte[]> export(@RequestHeader(value="Authorization", required=false) String auth,@RequestParam(defaultValue="summary") String type) {
        admin(auth); String kind=type.toLowerCase(Locale.ROOT); List<Map<String,Object>> rows;
        switch(kind) {
            case "users" -> rows=userListData();
            case "tasks" -> rows=taskListData();
            case "subjects" -> rows=subjectListData();
            case "sessions", "study-sessions" -> rows=sessionListData();
            case "goals" -> rows=goalListData();
            case "achievements" -> rows=achievementListData();
            case "settings" -> rows=settingsListData();
            case "quizzes", "quiz-attempts" -> rows=quizAttemptData();
            case "summary" -> rows=List.of(row("users",users.count(),"tasks",tasks.count(),"sessions",sessions.count(),"subjects",subjects.count(),"goals",goals.count(),"quizAttempts",attempts.count(),"feedback",feedback.count(),"achievements",achievements.count()));
            default -> throw new IllegalArgumentException("Unsupported report type.");
        }
        String csv=csv(rows); return ResponseEntity.ok().contentType(MediaType.parseMediaType("text/csv; charset=UTF-8")).header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=studysync-admin-"+kind+".csv").body(csv.getBytes(StandardCharsets.UTF_8));
    }
    private List<Map<String,Object>> userListData(){return users.findAll().stream().map(u->row("id",u.getId(),"fullName",u.getFullName(),"email",u.getEmail(),"role",u.getRole(),"createdAt",u.getCreatedAt())).toList();}
    private List<Map<String,Object>> taskListData(){return tasks.findAll().stream().map(t->row("id",t.getId(),"title",t.getTitle(),"status",t.getStatus(),"priority",t.getPriority(),"dueDate",t.getDueDate(),"owner",t.getUser().getFullName())).toList();}
    private List<Map<String,Object>> subjectListData(){return subjects.findAll().stream().map(s->row("id",s.getId(),"name",s.getName(),"owner",s.getUser().getFullName())).toList();}
    private List<Map<String,Object>> sessionListData(){return sessions.findAll().stream().map(s->row("id",s.getId(),"status",s.getStatus(),"startedAt",s.getStartedAt(),"durationSeconds",s.getDurationSeconds(),"owner",s.getUser().getFullName())).toList();}
    private List<Map<String,Object>> goalListData(){return goals.findAll().stream().map(g->row("id",g.getId(),"title",g.getTitle(),"progress",g.getProgress(),"completed",g.isCompleted(),"owner",g.getUser().getFullName())).toList();}
    private List<Map<String,Object>> achievementListData(){return achievements.findAll().stream().map(a->row("id",a.getId(),"code",a.getCode(),"title",a.getTitle(),"owner",a.getUser().getFullName())).toList();}
    private List<Map<String,Object>> settingsListData(){return settings.findAll().stream().map(s->row("id",s.getId(),"dailyStudyGoalMinutes",s.getDailyStudyGoalMinutes(),"weekStartsOn",s.getWeekStartsOn(),"owner",s.getUser().getFullName())).toList();}
    private List<Map<String,Object>> quizAttemptData(){return attempts.findAll().stream().map(a->row("id",a.getId(),"studentName",a.getStudentName(),"studentEmail",a.getStudentEmail(),"quiz",a.getQuiz().getTitle(),"status",a.getStatus(),"score",a.getScore(),"totalQuestions",a.getTotalQuestions(),"startedAt",a.getStartTime(),"submittedAt",a.getSubmissionTime())).toList();}
    private String csv(List<Map<String,Object>> rows) {
        if(rows.isEmpty()) return "No records\n";
        List<String> headers=new ArrayList<>(rows.get(0).keySet()); StringBuilder out=new StringBuilder(headers.stream().map(this::escape).collect(Collectors.joining(","))).append("\r\n");
        for(Map<String,Object> row:rows) out.append(headers.stream().map(h->escape(row.get(h))).collect(Collectors.joining(","))).append("\r\n"); return out.toString();
    }
    private String escape(Object value){String s=Objects.toString(value,"");return "\""+s.replace("\"","\"\"")+"\"";}
}
