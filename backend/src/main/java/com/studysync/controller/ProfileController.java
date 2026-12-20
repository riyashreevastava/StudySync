package com.studysync.controller;

import com.studysync.dto.*;
import com.studysync.service.AuthService;
import com.studysync.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
public class ProfileController extends AcademicControllerSupport {
    private final ProfileService profiles;
    public ProfileController(AuthService auth, ProfileService profiles) { super(auth); this.profiles = profiles; }
    @GetMapping public ApiResponse<ProfileDTO> get(@RequestHeader(value="Authorization", required=false) String auth) { return ApiResponse.success("Profile loaded.", profiles.get(authenticatedUser(auth))); }
    @PutMapping public ApiResponse<ProfileDTO> update(@RequestHeader(value="Authorization", required=false) String auth, @Valid @RequestBody ProfileUpdateDTO body) { return ApiResponse.success("Profile saved.", profiles.update(authenticatedUser(auth), body)); }
}
