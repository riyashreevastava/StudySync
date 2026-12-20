package com.studysync.controller;

import com.studysync.dto.*;
import com.studysync.service.AuthService;
import com.studysync.service.UserSettingsService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settings")
public class UserSettingsController extends AcademicControllerSupport {
    private final UserSettingsService settings;
    public UserSettingsController(AuthService auth, UserSettingsService settings) { super(auth); this.settings = settings; }
    @GetMapping public ApiResponse<UserSettingsDTO> get(@RequestHeader(value="Authorization", required=false) String auth) { return ApiResponse.success("Settings loaded.", settings.get(authenticatedUser(auth))); }
    @PutMapping public ApiResponse<UserSettingsDTO> update(@RequestHeader(value="Authorization", required=false) String auth, @Valid @RequestBody UserSettingsRequestDTO body) { return ApiResponse.success("Settings saved.", settings.update(authenticatedUser(auth), body)); }
}
