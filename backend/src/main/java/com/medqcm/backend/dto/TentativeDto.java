package com.medqcm.backend.dto;

import java.time.LocalDateTime;

public record TentativeDto(
		Long id,
		Double score,
		Integer totalQuestions,
		Integer bonnesReponses,
		LocalDateTime datePassage,
		Long coursId) {
}
