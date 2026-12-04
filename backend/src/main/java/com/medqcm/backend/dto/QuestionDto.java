package com.medqcm.backend.dto;

import java.util.List;

public record QuestionDto(
		Long id,
		String enonce,
		List<ChoixDto> choix,
		String explication) {
}
