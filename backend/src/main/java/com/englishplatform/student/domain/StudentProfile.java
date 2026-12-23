package com.englishplatform.student.domain;

import com.englishplatform.auth.domain.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "student_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class StudentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "current_cefr_level", nullable = false, length = 10)
    @Builder.Default
    private CefrLevel currentCefrLevel = CefrLevel.A1;

    @Column(name = "daily_goal_minutes", nullable = false)
    @Builder.Default
    private int dailyGoalMinutes = 30;

    @Column(name = "today_studied_minutes", nullable = false)
    @Builder.Default
    private int todayStudiedMinutes = 0;

    @Column(name = "current_streak_days", nullable = false)
    @Builder.Default
    private int currentStreakDays = 0;

    @Column(name = "longest_streak_days", nullable = false)
    @Builder.Default
    private int longestStreakDays = 0;

    @Column(name = "last_studied_date")
    private LocalDate lastStudiedDate;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "learning_preferences")
    @Builder.Default
    private LearningPreferences learningPreferences = new LearningPreferences();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    public void recordStudyTime(int minutes) {
        LocalDate today = LocalDate.now();
        if (this.lastStudiedDate == null || !this.lastStudiedDate.equals(today)) {
            // Novo dia detectado
            if (this.lastStudiedDate != null && this.lastStudiedDate.equals(today.minusDays(1))) {
                this.currentStreakDays++;
            } else if (this.lastStudiedDate == null || !this.lastStudiedDate.equals(today)) {
                this.currentStreakDays = 1;
            }
            if (this.currentStreakDays > this.longestStreakDays) {
                this.longestStreakDays = this.currentStreakDays;
            }
            this.todayStudiedMinutes = 0;
            this.lastStudiedDate = today;
        }
        this.todayStudiedMinutes += Math.max(1, minutes);
    }

    public int getProgressPercentage() {
        if (this.dailyGoalMinutes <= 0) return 100;
        return Math.min(100, (int) Math.round(((double) this.todayStudiedMinutes / this.dailyGoalMinutes) * 100.0));
    }

    public boolean isGoalAchieved() {
        return this.todayStudiedMinutes >= this.dailyGoalMinutes;
    }

    public int getRemainingMinutes() {
        return Math.max(0, this.dailyGoalMinutes - this.todayStudiedMinutes);
    }
}

