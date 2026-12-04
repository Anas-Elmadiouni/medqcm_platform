package com.medqcm.backend.repository;

import com.medqcm.backend.entity.Tentative;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TentativeRepository extends JpaRepository<Tentative, Long> {

	List<Tentative> findByUserIdOrderByDatePassageDesc(Long userId);
}
