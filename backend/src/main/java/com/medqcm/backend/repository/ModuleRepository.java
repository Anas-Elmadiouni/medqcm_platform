package com.medqcm.backend.repository;

import com.medqcm.backend.entity.Module;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ModuleRepository extends JpaRepository<Module, Long> {

	List<Module> findByAnneeEtude(Integer anneeEtude);
}
