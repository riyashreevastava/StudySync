package com.studysync.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.studysync.dto.*;
import com.studysync.model.StudentProfile;
import com.studysync.model.User;
import com.studysync.repository.StudentProfileRepository;
import com.studysync.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ProfileService {

    private final UserRepository users;
    private final StudentProfileRepository profileRepository;
    private final ObjectMapper objectMapper;

    public ProfileService(UserRepository users, StudentProfileRepository profileRepository, ObjectMapper objectMapper) {
        this.users = users;
        this.profileRepository = profileRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public ProfileDTO get(User user) {
        if (user == null) {
            throw new SecurityException("Authentication required to access profile.");
        }
        User savedUser = users.findById(user.getId())
                .orElseThrow(() -> new NoSuchElementException("Profile not found."));
        StudentProfile profile = profileRepository.findByUserId(savedUser.getId())
                .orElse(null);
        return toDTO(savedUser, profile);
    }

    @Transactional
    public ProfileDTO update(User user, ProfileUpdateDTO request) {
        if (user == null) {
            throw new SecurityException("Authentication required to update profile.");
        }
        User savedUser = users.findById(user.getId())
                .orElseThrow(() -> new NoSuchElementException("Profile not found."));

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            savedUser.setFullName(request.getFullName().trim());
            savedUser = users.save(savedUser);
        }

        final User finalUser = savedUser;
        StudentProfile profile = profileRepository.findByUserId(finalUser.getId())
                .orElseGet(() -> new StudentProfile(finalUser));

        if (request.getHeadline() != null) profile.setHeadline(request.getHeadline().trim());
        if (request.getPhone() != null) profile.setPhone(request.getPhone().trim());
        if (request.getLocation() != null) profile.setLocation(request.getLocation().trim());
        if (request.getAvatarUrl() != null) profile.setAvatarUrl(request.getAvatarUrl().trim());
        if (request.getCareerObjective() != null) profile.setCareerObjective(request.getCareerObjective().trim());
        if (request.getProfessionalSummary() != null) profile.setProfessionalSummary(request.getProfessionalSummary().trim());
        if (request.getLinkedin() != null) profile.setLinkedin(request.getLinkedin().trim());
        if (request.getGithub() != null) profile.setGithub(request.getGithub().trim());
        if (request.getPortfolio() != null) profile.setPortfolio(request.getPortfolio().trim());
        if (request.getOtherLinks() != null) profile.setOtherLinks(request.getOtherLinks().trim());

        try {
            if (request.getEducation() != null) {
                profile.setEducationJson(objectMapper.writeValueAsString(request.getEducation()));
            }
            if (request.getTechnicalSkills() != null) {
                profile.setTechnicalSkillsJson(objectMapper.writeValueAsString(request.getTechnicalSkills()));
            }
            if (request.getSoftSkills() != null) {
                profile.setSoftSkillsJson(objectMapper.writeValueAsString(request.getSoftSkills()));
            }
            if (request.getProjects() != null) {
                profile.setProjectsJson(objectMapper.writeValueAsString(request.getProjects()));
            }
            if (request.getExperience() != null) {
                profile.setExperienceJson(objectMapper.writeValueAsString(request.getExperience()));
            }
            if (request.getCertifications() != null) {
                profile.setCertificationsJson(objectMapper.writeValueAsString(request.getCertifications()));
            }
            if (request.getAchievements() != null) {
                profile.setAchievementsJson(objectMapper.writeValueAsString(request.getAchievements()));
            }
        } catch (Exception e) {
            throw new RuntimeException("Error serializing profile sections: " + e.getMessage(), e);
        }

        profile.setUpdatedAt(LocalDateTime.now());
        profile = profileRepository.save(profile);

        return toDTO(savedUser, profile);
    }

    private ProfileDTO toDTO(User user, StudentProfile profile) {
        ProfileDTO dto = new ProfileDTO(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );

        if (profile != null) {
            dto.setUpdatedAt(profile.getUpdatedAt());
            dto.setHeadline(profile.getHeadline());
            dto.setPhone(profile.getPhone());
            dto.setLocation(profile.getLocation());
            dto.setAvatarUrl(profile.getAvatarUrl());
            dto.setCareerObjective(profile.getCareerObjective());
            dto.setProfessionalSummary(profile.getProfessionalSummary());
            dto.setLinkedin(profile.getLinkedin());
            dto.setGithub(profile.getGithub());
            dto.setPortfolio(profile.getPortfolio());
            dto.setOtherLinks(profile.getOtherLinks());

            try {
                if (profile.getEducationJson() != null && !profile.getEducationJson().isBlank()) {
                    dto.setEducation(objectMapper.readerForListOf(EducationItemDTO.class).readValue(profile.getEducationJson()));
                }
                if (profile.getTechnicalSkillsJson() != null && !profile.getTechnicalSkillsJson().isBlank()) {
                    dto.setTechnicalSkills(objectMapper.readValue(profile.getTechnicalSkillsJson(), TechnicalSkillsDTO.class));
                }
                if (profile.getSoftSkillsJson() != null && !profile.getSoftSkillsJson().isBlank()) {
                    dto.setSoftSkills(objectMapper.readerForListOf(String.class).readValue(profile.getSoftSkillsJson()));
                }
                if (profile.getProjectsJson() != null && !profile.getProjectsJson().isBlank()) {
                    dto.setProjects(objectMapper.readerForListOf(ProjectItemDTO.class).readValue(profile.getProjectsJson()));
                }
                if (profile.getExperienceJson() != null && !profile.getExperienceJson().isBlank()) {
                    dto.setExperience(objectMapper.readerForListOf(ExperienceItemDTO.class).readValue(profile.getExperienceJson()));
                }
                if (profile.getCertificationsJson() != null && !profile.getCertificationsJson().isBlank()) {
                    dto.setCertifications(objectMapper.readerForListOf(CertificationItemDTO.class).readValue(profile.getCertificationsJson()));
                }
                if (profile.getAchievementsJson() != null && !profile.getAchievementsJson().isBlank()) {
                    dto.setAchievements(objectMapper.readerForListOf(ProfileAchievementDTO.class).readValue(profile.getAchievementsJson()));
                }
            } catch (Exception e) {
                // If parsing fails, preserve safe defaults
            }
        }

        return dto;
    }
}
