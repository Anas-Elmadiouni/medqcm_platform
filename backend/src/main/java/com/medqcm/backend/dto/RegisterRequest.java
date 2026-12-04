package com.medqcm.backend.dto;

public record RegisterRequest(
		String nomComplet,
		String email,
		String password,
		Integer anneeEtude) {
}
