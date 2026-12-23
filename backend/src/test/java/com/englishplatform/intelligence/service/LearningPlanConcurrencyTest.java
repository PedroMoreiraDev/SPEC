package com.englishplatform.intelligence.service;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.domain.UserRole;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.intelligence.dto.LearningPlanDto;
import com.englishplatform.intelligence.repository.LearningPlanRepository;
import com.englishplatform.student.domain.CefrLevel;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class LearningPlanConcurrencyTest {

    @Autowired
    private LearningPlanGeneratorService learningPlanService;

    @Autowired
    private LearningPlanRepository learningPlanRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private UserRepository userRepository;

    private StudentProfile studentProfile;

    @BeforeEach
    void setUp() {
        User user = userRepository.save(User.builder()
                .fullName("Concurrency User")
                .email("concurrency." + UUID.randomUUID() + "@test.com")
                .passwordHash("hash")
                .role(UserRole.ROLE_STUDENT)
                .build());

        studentProfile = studentProfileRepository.save(StudentProfile.builder()
                .user(user)
                .currentCefrLevel(CefrLevel.A1)
                .dailyGoalMinutes(30)
                .build());
    }

    @Test
    @DisplayName("Concorrência: Múltiplas threads gerando plano diário simultaneamente devem receber o mesmo plano sem duplicatas")
    void shouldHandleConcurrentPlanGenerationWithoutDuplicates() throws Exception {
        int threadCount = 4;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);

        List<LearningPlanDto> results = Collections.synchronizedList(new ArrayList<>());
        List<Throwable> errors = Collections.synchronizedList(new ArrayList<>());

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await(); // Disparo sincronizado simultâneo
                    LearningPlanDto plan = learningPlanService.getOrCreateTodayPlan(studentProfile.getId(), null);
                    results.add(plan);
                } catch (Throwable t) {
                    errors.add(t);
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        boolean completed = doneLatch.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        assertThat(completed).isTrue();
        assertThat(errors).as("Nenhuma thread deve falhar com exceção não tratada").isEmpty();
        assertThat(results).hasSize(threadCount);

        // Todos os resultados devem ter o mesmo ID de plano
        UUID expectedPlanId = results.get(0).getId();
        for (LearningPlanDto dto : results) {
            assertThat(dto.getId()).isEqualTo(expectedPlanId);
        }

        // No banco de dados deve existir exatamente 1 plano para este estudante
        long totalPlansInDb = learningPlanRepository.findAll().stream()
                .filter(p -> p.getStudentProfile().getId().equals(studentProfile.getId()))
                .count();
        assertThat(totalPlansInDb).isEqualTo(1);
    }
}
