package com.medqcm.backend.dto;

import java.util.Map;

public record SoumissionQcmRequest(Long coursId, Map<Long, Long> reponsesUtilisateur) {
}
