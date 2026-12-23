package com.englishplatform.intelligence.repository;

import com.englishplatform.intelligence.domain.AdventureGenre;
import com.englishplatform.intelligence.domain.AdventureStory;
import com.englishplatform.student.domain.CefrLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdventureStoryRepository extends JpaRepository<AdventureStory, String> {

    List<AdventureStory> findByGenre(AdventureGenre genre);

    List<AdventureStory> findByTargetCefr(CefrLevel targetCefr);

    List<AdventureStory> findByGenreAndTargetCefr(AdventureGenre genre, CefrLevel targetCefr);
}
