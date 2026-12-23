package com.englishplatform.intelligence.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyStudyConsistencyDto {
    private LocalDate date;
    private String dayOfWeek; // Seg, Ter, Qua, etc.
    private int minutesStudied;
    private boolean goalMet;
}
