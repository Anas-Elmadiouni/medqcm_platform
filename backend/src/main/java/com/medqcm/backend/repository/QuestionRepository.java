package com.medqcm.backend.repository;

import com.medqcm.backend.entity.Question;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionRepository extends JpaRepository<Question, Long> {

	List<Question> findByCoursId(Long coursId);

	List<Question> findByCoursIdAndValideParAdminTrue(Long coursId);
}
