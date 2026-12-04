package com.medqcm.backend.controller;

import com.medqcm.backend.dto.ChoixDto;
import com.medqcm.backend.dto.CoursDto;
import com.medqcm.backend.dto.QuestionDto;
import com.medqcm.backend.entity.Choix;
import com.medqcm.backend.entity.Cours;
import com.medqcm.backend.entity.Question;
import com.medqcm.backend.service.CoursService;
import io.minio.errors.MinioException;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/cours")
public class CoursController {

	private final CoursService coursService;

	public CoursController(CoursService coursService) {
		this.coursService = coursService;
	}

	@PostMapping("/upload")
	public CoursDto upload(
			@RequestParam Long moduleId,
			@RequestParam String titre,
			@RequestParam("file") MultipartFile file,
			@RequestParam(defaultValue = "5") int nbQuestions)
			throws IOException, GeneralSecurityException, MinioException {
		return toDto(coursService.uploadEtAnalyserCours(moduleId, titre, file, nbQuestions));
	}

	@GetMapping("/module/{moduleId}")
	public List<CoursDto> findByModule(@PathVariable Long moduleId) {
		return coursService.findByModuleId(moduleId).stream().map(CoursController::toDto).toList();
	}

	@GetMapping("/{coursId}/qcms")
	public List<QuestionDto> findQcms(@PathVariable Long coursId) {
		return coursService.findValidatedQuestions(coursId).stream()
				.map(CoursController::toQuestionDto)
				.toList();
	}

	private static CoursDto toDto(Cours cours) {
		return new CoursDto(
				cours.getId(),
				cours.getTitre(),
				cours.getPdfUrl(),
				cours.getResumeAi(),
				cours.getModule().getId(),
				cours.getDateCreation());
	}

	private static QuestionDto toQuestionDto(Question question) {
		List<ChoixDto> choix = question.getChoix().stream()
				.map(CoursController::toChoixDto)
				.toList();
		return new QuestionDto(question.getId(), question.getEnonce(), choix, question.getExplication());
	}

	private static ChoixDto toChoixDto(Choix choix) {
		return new ChoixDto(choix.getId(), choix.getTexte());
	}
}
