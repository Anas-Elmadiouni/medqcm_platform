package com.medqcm.backend.dto;

import java.time.LocalDateTime;

public record CoursDto(
		Long id,
		String titre,
		String pdfUrl,
		String resumeAi,
		Long moduleId,
		LocalDateTime dateCreation) {
}
