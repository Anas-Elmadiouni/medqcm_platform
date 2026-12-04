package com.medqcm.backend.dto;

public record ExplicationQcmDto(
		Long questionId,
		Long choixUtilisateurId,
		Long bonneReponseId,
		boolean correcte,
		String explication) {
}
