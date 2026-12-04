package com.medqcm.backend.repository;

import com.medqcm.backend.entity.Cours;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CoursRepository extends JpaRepository<Cours, Long> {

	List<Cours> findByModuleId(Long moduleId);
}
