package com.studysync.controller;

import com.studysync.dto.*;
import com.studysync.service.AuthService;
import com.studysync.service.AchievementService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/achievements")
public class AchievementsController extends AcademicControllerSupport {
    private final AchievementService achievements;
    public AchievementsController(AuthService auth, AchievementService achievements) { super(auth); this.achievements=achievements; }
    @GetMapping public ApiResponse<List<AchievementDTO>> list(@RequestHeader(value="Authorization", required=false) String auth) { return ApiResponse.success("Achievements loaded.",achievements.evaluate(authenticatedUser(auth))); }
}
