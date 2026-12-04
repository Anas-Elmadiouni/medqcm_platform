package com.medqcm.backend.controller;

import com.medqcm.backend.dto.ExplicationQcmDto;
import com.medqcm.backend.dto.SoumissionQcmRequest;
import com.medqcm.backend.dto.SoumissionQcmResponse;
import com.medqcm.backend.dto.TentativeDto;
import com.medqcm.backend.entity.Choix;
import com.medqcm.backend.entity.Cours;
import com.medqcm.backend.entity.Question;
import com.medqcm.backend.entity.Tentative;
import com.medqcm.backend.entity.User;
import com.medqcm.backend.repository.CoursRepository;
import com.medqcm.backend.repository.QuestionRepository;
import com.medqcm.backend.repository.TentativeRepository;
import com.medqcm.backend.repository.UserRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/tentatives")
public class TentativeController {

	private final UserRepository userRepository;
	private final CoursRepository coursRepository;
	private final QuestionRepository questionRepository;
	private final TentativeRepository tentativeRepository;

	public TentativeController(
			UserRepository userRepository,
			CoursRepository coursRepository,
			QuestionRepository questionRepository,
			TentativeRepository tentativeRepository) {
		this.userRepository = userRepository;
		this.coursRepository = coursRepository;
		this.questionRepository = questionRepository;
		this.tentativeRepository = tentativeRepository;
	}

	@PostMapping("/soumettre")
	@Transactional
	public SoumissionQcmResponse soumettre(
			@RequestBody SoumissionQcmRequest request, Authentication authentication) {
		if (request.coursId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le cours est obligatoire");
		}
		User user = userRepository.findByEmail(authentication.getName())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
		Cours cours = coursRepository.findById(request.coursId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cours introuvable"));
		List<Question> questions = questionRepository
				.findByCoursIdAndValideParAdminTrue(cours.getId());
		if (questions.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ce cours ne contient aucun QCM validé");
		}

		Map<Long, Long> answers = request.reponsesUtilisateur() == null
				? Map.of()
				: request.reponsesUtilisateur();
		List<ExplicationQcmDto> explanations = new ArrayList<>();
		int correctAnswers = 0;
		for (Question question : questions) {
			Long submittedChoiceId = answers.get(question.getId());
			Choix correctChoice = question.getChoix().stream()
					.filter(Choix::isEstCorrect)
					.findFirst()
					.orElseThrow(() -> new IllegalStateException(
							"Question sans réponse correcte: " + question.getId()));
			Choix submittedChoice = submittedChoiceId == null
					? null
					: question.getChoix().stream()
							.filter(choice -> choice.getId().equals(submittedChoiceId))
							.findFirst()
							.orElseThrow(() -> new ResponseStatusException(
									HttpStatus.BAD_REQUEST,
									"Une réponse ne correspond pas à un choix de la question"));
			boolean correct = submittedChoice != null && submittedChoice.isEstCorrect();
			if (correct) {
				correctAnswers++;
			}
			explanations.add(new ExplicationQcmDto(
					question.getId(),
					submittedChoiceId,
					correctChoice.getId(),
					correct,
					question.getExplication()));
		}
		for (Long questionId : answers.keySet()) {
			if (questions.stream().noneMatch(question -> question.getId().equals(questionId))) {
				throw new ResponseStatusException(
						HttpStatus.BAD_REQUEST, "La soumission contient une question inconnue");
			}
		}

		double score = (double) correctAnswers * 20 / questions.size();
		Tentative tentative = Tentative.builder()
				.score(score)
				.totalQuestions(questions.size())
				.bonnesReponses(correctAnswers)
				.user(user)
				.cours(cours)
				.build();
		tentativeRepository.save(tentative);
		return new SoumissionQcmResponse(score, correctAnswers, questions.size(), explanations);
	}

	@GetMapping("/mes-stats")
	@Transactional(readOnly = true)
	public List<TentativeDto> mesStats(Authentication authentication) {
		User user = userRepository.findByEmail(authentication.getName())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
		return tentativeRepository.findByUserIdOrderByDatePassageDesc(user.getId()).stream()
				.map(tentative -> new TentativeDto(
						tentative.getId(),
						tentative.getScore(),
						tentative.getTotalQuestions(),
						tentative.getBonnesReponses(),
						tentative.getDatePassage(),
						tentative.getCours().getId()))
				.toList();
	}
}
