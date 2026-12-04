package com.medqcm.backend.dto;

import java.util.List;

public record SoumissionQcmResponse(
		double score,
		int bonnesReponses,
		int totalQuestions,
		List<ExplicationQcmDto> explications) {
}
