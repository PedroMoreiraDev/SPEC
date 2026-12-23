package com.englishplatform.curriculum.repository;

import com.englishplatform.curriculum.domain.Module;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ModuleRepository extends JpaRepository<Module, UUID> {
    List<Module> findByCourseIdOrderBySortOrderAsc(UUID courseId);
}
