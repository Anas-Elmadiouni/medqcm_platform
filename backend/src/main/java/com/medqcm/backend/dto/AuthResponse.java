package com.medqcm.backend.dto;

public record AuthResponse(
		String token,
		Long id,
		String nomComplet,
		String email,
		String role,
		Integer anneeEtude) {
}
