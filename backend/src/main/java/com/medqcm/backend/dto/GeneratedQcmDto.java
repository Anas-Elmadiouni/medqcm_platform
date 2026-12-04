package com.medqcm.backend.dto;

import java.util.List;

public record GeneratedQcmDto(
		String enonce,
		List<String> options,
		int indexBonneReponse,
		String explication) {
}
