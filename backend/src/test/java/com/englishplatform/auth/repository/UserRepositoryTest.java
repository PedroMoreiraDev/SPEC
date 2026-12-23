package com.englishplatform.auth.repository;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.domain.UserRole;
import com.englishplatform.student.domain.CefrLevel;
import com.englishplatform.student.domain.LearningPreferences;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Test
    @DisplayName("Deve persistir e recuperar um usuário e seu perfil de estudante com sucesso")
    void shouldPersistAndRetrieveUserAndStudentProfile() {
        // Arrange
        User user = User.builder()
                .email("pedro.student@example.com")
                .passwordHash("$2a$12$e8gqW5hH8.sampleHashPlaceholder")
                .fullName("Pedro Student")
                .role(UserRole.ROLE_STUDENT)
                .active(true)
                .build();

        User savedUser = userRepository.save(user);

        StudentProfile profile = StudentProfile.builder()
                .user(savedUser)
                .currentCefrLevel(CefrLevel.A2)
                .dailyGoalMinutes(45)
                .learningPreferences(LearningPreferences.builder()
                        .accent("BRITISH")
                        .interests(List.of("TECHNOLOGY", "TRAVEL"))
                        .build())
                .build();

        studentProfileRepository.save(profile);

        // Act
        Optional<User> foundUser = userRepository.findByEmail("pedro.student@example.com");
        Optional<StudentProfile> foundProfile = studentProfileRepository.findByUserId(savedUser.getId());

        // Assert
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getFullName()).isEqualTo("Pedro Student");
        assertThat(foundUser.get().getRole()).isEqualTo(UserRole.ROLE_STUDENT);

        assertThat(foundProfile).isPresent();
        assertThat(foundProfile.get().getCurrentCefrLevel()).isEqualTo(CefrLevel.A2);
        assertThat(foundProfile.get().getDailyGoalMinutes()).isEqualTo(45);
        assertThat(foundProfile.get().getLearningPreferences().getAccent()).isEqualTo("BRITISH");
    }
}

