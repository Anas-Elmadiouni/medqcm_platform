package com.medqcm.backend.service;

import com.medqcm.backend.dto.GeneratedQcmDto;
import com.medqcm.backend.entity.Choix;
import com.medqcm.backend.entity.Cours;
import com.medqcm.backend.entity.Module;
import com.medqcm.backend.entity.Question;
import com.medqcm.backend.repository.CoursRepository;
import com.medqcm.backend.repository.ModuleRepository;
import com.medqcm.backend.repository.QuestionRepository;
import io.minio.errors.MinioException;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CoursService {

	private final ModuleRepository moduleRepository;
	private final CoursRepository coursRepository;
	private final QuestionRepository questionRepository;
	private final StorageService storageService;
	private final AiMedicalService aiMedicalService;

	public CoursService(
			ModuleRepository moduleRepository,
			CoursRepository coursRepository,
			QuestionRepository questionRepository,
			StorageService storageService,
			AiMedicalService aiMedicalService) {
		this.moduleRepository = moduleRepository;
		this.coursRepository = coursRepository;
		this.questionRepository = questionRepository;
		this.storageService = storageService;
		this.aiMedicalService = aiMedicalService;
	}

	@Transactional
	public Cours uploadEtAnalyserCours(
			Long moduleId, String titre, MultipartFile file, int nbQuestions)
			throws IOException, GeneralSecurityException, MinioException {
		if (nbQuestions < 1) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le nombre de QCM doit être positif");
		}
		Module module = moduleRepository.findById(moduleId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Module introuvable"));
		String pdfUrl = storageService.uploadPdf(file);
		String contenu = storageService.extractTextFromPdf(file);
		String resume = aiMedicalService.genererResume(contenu);

		Cours cours = Cours.builder()
				.titre(titre)
				.pdfUrl(pdfUrl)
				.contenuExtrait(contenu)
				.resumeAi(resume)
				.module(module)
				.build();
		cours = coursRepository.save(cours);

		List<GeneratedQcmDto> qcms = aiMedicalService.genererQcms(contenu, nbQuestions);
		if (qcms == null || qcms.size() != nbQuestions) {
			throw new IllegalStateException("Le service IA n'a pas retourné le nombre de QCM demandé");
		}
		for (GeneratedQcmDto qcm : qcms) {
			if (qcm.options() == null
					|| qcm.options().size() != 4
					|| qcm.indexBonneReponse() < 0
					|| qcm.indexBonneReponse() >= qcm.options().size()) {
				throw new IllegalStateException("Le service IA a retourné un QCM invalide");
			}
			Question question = Question.builder()
					.enonce(qcm.enonce())
					.explication(qcm.explication())
					.valideParAdmin(true)
					.cours(cours)
					.choix(new ArrayList<>())
					.build();
			for (int index = 0; index < qcm.options().size(); index++) {
				question.getChoix().add(Choix.builder()
						.texte(qcm.options().get(index))
						.estCorrect(index == qcm.indexBonneReponse())
						.question(question)
						.build());
			}
			questionRepository.save(question);
		}
		return cours;
	}

	@Transactional(readOnly = true)
	public List<Cours> findByModuleId(Long moduleId) {
		return coursRepository.findByModuleId(moduleId);
	}

	@Transactional(readOnly = true)
	public List<Question> findValidatedQuestions(Long coursId) {
		return questionRepository.findByCoursIdAndValideParAdminTrue(coursId);
	}
}
