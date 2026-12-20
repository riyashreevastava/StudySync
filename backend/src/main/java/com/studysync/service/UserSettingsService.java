package com.studysync.service;

import com.studysync.dto.UserSettingsDTO;
import com.studysync.dto.UserSettingsRequestDTO;
import com.studysync.model.User;
import com.studysync.model.UserSettings;
import com.studysync.repository.UserSettingsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;
import java.util.Set;

@Service
public class UserSettingsService {
    private static final Set<String> WEEK_DAYS = Set.of("MONDAY", "SUNDAY");
    private final UserSettingsRepository settings;
    public UserSettingsService(UserSettingsRepository settings) { this.settings = settings; }
    @Transactional(readOnly = true)
    public UserSettingsDTO get(User user) {
        return settings.findByUserId(user.getId()).map(this::dto).orElse(new UserSettingsDTO(120, "MONDAY", null));
    }
    @Transactional
    public UserSettingsDTO update(User user, UserSettingsRequestDTO request) {
        if (request.dailyStudyGoalMinutes() == null || request.dailyStudyGoalMinutes() < 15 || request.dailyStudyGoalMinutes() > 720)
            throw new IllegalArgumentException("Daily study goal must be between 15 and 720 minutes.");
        String startsOn = request.weekStartsOn() == null ? "" : request.weekStartsOn().trim().toUpperCase(Locale.ROOT);
        if (!WEEK_DAYS.contains(startsOn)) throw new IllegalArgumentException("Week start day must be Monday or Sunday.");
        UserSettings value = settings.findByUserId(user.getId()).orElseGet(() -> new UserSettings(user));
        value.setDailyStudyGoalMinutes(request.dailyStudyGoalMinutes());
        value.setWeekStartsOn(startsOn);
        return dto(settings.save(value));
    }
    private UserSettingsDTO dto(UserSettings value) { return new UserSettingsDTO(value.getDailyStudyGoalMinutes(), value.getWeekStartsOn(), value.getUpdatedAt()); }
}
