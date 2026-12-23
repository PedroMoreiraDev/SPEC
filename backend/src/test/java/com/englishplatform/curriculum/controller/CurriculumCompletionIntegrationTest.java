package com.englishplatform.curriculum.controller;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.domain.UserRole;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.curriculum.domain.Lesson;
import com.englishplatform.curriculum.repository.LessonRepository;
import com.englishplatform.student.domain.CefrLevel;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CurriculumCompletionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private LessonRepository lessonRepository;

    private static final String TEST_EMAIL = "sprint1_student@example.com";

    @BeforeEach
    void setUp() {
        User user = userRepository.findByEmail(TEST_EMAIL).orElseGet(() -> userRepository.save(User.builder()
                .email(TEST_EMAIL)
                .passwordHash("hashed")
                .fullName("Sprint 1 Student")
                .role(UserRole.ROLE_STUDENT)
                .active(true)
                .build()));

        studentProfileRepository.findByUserId(user.getId()).orElseGet(() -> studentProfileRepository.save(StudentProfile.builder()
                .user(user)
                .currentCefrLevel(CefrLevel.A2)
                .dailyGoalMinutes(30)
                .build()));
    }

    @Test
    @DisplayName("Todas as 20 lições do currículo (A1–B2) devem possuir 8 ciclos pedagógicos completos")
    @WithMockUser(username = TEST_EMAIL, roles = {"STUDENT"})
    void shouldSeedAllTwentyLessonsAcrossA1ToB2WithEightSteps() throws Exception {
        List<Lesson> lessons = lessonRepository.findAll();
        assertEquals(20, lessons.size(), "Esperado exatamente 20 lições oficiais (5 A1 + 5 A2 + 5 B1 + 5 B2)");
        for (Lesson lesson : lessons) {
            assertEquals(8, lesson.getSteps().size(), "Lição '" + lesson.getTitle() + "' deve possuir 8 etapas");
        }

        mockMvc.perform(get("/api/v1/curriculum/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].targetCefrLevel", is("A1")))
                .andExpect(jsonPath("$[0].totalLessonsCount", is(5)))
                .andExpect(jsonPath("$[1].targetCefrLevel", is("A2")))
                .andExpect(jsonPath("$[1].totalLessonsCount", is(5)))
                .andExpect(jsonPath("$[2].targetCefrLevel", is("B1")))
                .andExpect(jsonPath("$[2].totalLessonsCount", is(5)))
                .andExpect(jsonPath("$[3].targetCefrLevel", is("B2")))
                .andExpect(jsonPath("$[3].totalLessonsCount", is(5)));
    }

    @Test
    @DisplayName("Deve concluir lição, persistir conclusão, registrar evidência no LIE e marcar completed=true no catálogo")
    @WithMockUser(username = TEST_EMAIL, roles = {"STUDENT"})
    void shouldPersistLessonCompletionAndReflectInDetail() throws Exception {
        Lesson targetLesson = lessonRepository.findAll().stream()
                .filter(l -> l.getTitle().contains("Hotel"))
                .findFirst()
                .orElseThrow();

        String payload = """
                {
                  "overallScore": 94,
                  "durationMinutes": 15,
                  "chunksSaved": 3,
                  "productionText": "Good evening! I have a reservation under Pedro for three nights. Here you go. By the way, what time is breakfast served?"
                }
                """;

        mockMvc.perform(post("/api/v1/curriculum/lessons/" + targetLesson.getId() + "/complete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lessonId", is(targetLesson.getId().toString())))
                .andExpect(jsonPath("$.completed", is(true)))
                .andExpect(jsonPath("$.overallScore", is(94)))
                .andExpect(jsonPath("$.bestScore", is(94)))
                .andExpect(jsonPath("$.lieEvidenceRecorded", is(true)))
                .andExpect(jsonPath("$.todayStudiedMinutes", greaterThanOrEqualTo(15)));

        mockMvc.perform(get("/api/v1/curriculum/lessons/" + targetLesson.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed", is(true)))
                .andExpect(jsonPath("$.bestScore", is(94)))
                .andExpect(jsonPath("$.steps", hasSize(8)));
    }
}
