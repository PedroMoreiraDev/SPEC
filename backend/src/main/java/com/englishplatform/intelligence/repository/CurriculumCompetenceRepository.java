package com.englishplatform.intelligence.repository;

import com.englishplatform.intelligence.domain.CurriculumCompetence;
import com.englishplatform.intelligence.domain.SkillCategory;
import com.englishplatform.student.domain.CefrLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CurriculumCompetenceRepository extends JpaRepository<CurriculumCompetence, String> {
    List<CurriculumCompetence> findByTargetCefrAndSkillCategoryOrderBySortOrderAsc(CefrLevel targetCefr, SkillCategory skillCategory);
}
