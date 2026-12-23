package com.englishplatform.student.service;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.dto.DailyGoalProgressDto;
import com.englishplatform.student.repository.StudentProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.NoSuchElementException;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;

    @Transactional(readOnly = true)
    public DailyGoalProgressDto getDailyGoalProgress(String userEmail) {
        StudentProfile profile = getProfileByUserEmail(userEmail);
        checkAndResetDailyProgressIfNewDay(profile);
        return mapToDto(profile);
    }

    @Transactional
    public DailyGoalProgressDto logStudyTime(String userEmail, int minutes, String activity) {
        StudentProfile profile = getProfileByUserEmail(userEmail);
        profile.recordStudyTime(minutes);
        studentProfileRepository.save(profile);
        log.info("Registrado {} minutos de estudo para o aluno '{}' (Atividade: {}). Total hoje: {}/{} min.",
                minutes, userEmail, activity, profile.getTodayStudiedMinutes(), profile.getDailyGoalMinutes());
        return mapToDto(profile);
    }

    @Transactional
    public DailyGoalProgressDto updateDailyGoal(String userEmail, int newDailyGoalMinutes) {
        StudentProfile profile = getProfileByUserEmail(userEmail);
        profile.setDailyGoalMinutes(newDailyGoalMinutes);
        studentProfileRepository.save(profile);
        log.info("Meta diária atualizada para {} minutos para o aluno '{}'.", newDailyGoalMinutes, userEmail);
        return mapToDto(profile);
    }

    @Transactional
    public DailyGoalProgressDto updateCefrLevel(String userEmail, com.englishplatform.student.domain.CefrLevel level, Integer score) {
        StudentProfile profile = getProfileByUserEmail(userEmail);
        profile.setCurrentCefrLevel(level);
        studentProfileRepository.save(profile);
        log.info("Nível CEFR diagnosticado atualizado para '{}' (score: {}) para o aluno '{}'.", level, score, userEmail);
        return mapToDto(profile);
    }

    private StudentProfile getProfileByUserEmail(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new NoSuchElementException("Usuário não encontrado: " + userEmail));
        return studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new NoSuchElementException("Perfil do aluno não encontrado para: " + userEmail));
    }

    private void checkAndResetDailyProgressIfNewDay(StudentProfile profile) {
        LocalDate today = LocalDate.now();
        if (profile.getLastStudiedDate() != null && !profile.getLastStudiedDate().equals(today)) {
            profile.setTodayStudiedMinutes(0);
        }
    }

    private DailyGoalProgressDto mapToDto(StudentProfile profile) {
        return DailyGoalProgressDto.builder()
                .dailyGoalMinutes(profile.getDailyGoalMinutes())
                .todayStudiedMinutes(profile.getTodayStudiedMinutes())
                .remainingMinutes(profile.getRemainingMinutes())
                .progressPercentage(profile.getProgressPercentage())
                .isGoalAchieved(profile.isGoalAchieved())
                .currentStreakDays(profile.getCurrentStreakDays())
                .longestStreakDays(profile.getLongestStreakDays())
                .lastStudiedDate(profile.getLastStudiedDate())
                .build();
    }
}

