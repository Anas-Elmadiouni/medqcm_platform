package com.medqcm.backend.controller;

import com.medqcm.backend.dto.ModuleDto;
import com.medqcm.backend.dto.ModuleRequest;
import com.medqcm.backend.entity.Module;
import com.medqcm.backend.repository.ModuleRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/modules")
public class ModuleController {

	private final ModuleRepository moduleRepository;

	public ModuleController(ModuleRepository moduleRepository) {
		this.moduleRepository = moduleRepository;
	}

	@GetMapping({"", "/"})
	public List<ModuleDto> findAll() {
		return moduleRepository.findAll().stream().map(ModuleController::toDto).toList();
	}

	@PostMapping({"", "/"})
	public ModuleDto create(@RequestBody ModuleRequest request) {
		Module module = Module.builder()
				.nom(request.nom())
				.description(request.description())
				.anneeEtude(request.anneeEtude())
				.build();
		return toDto(moduleRepository.save(module));
	}

	private static ModuleDto toDto(Module module) {
		return new ModuleDto(module.getId(), module.getNom(), module.getDescription(), module.getAnneeEtude());
	}
}
