package com.medqcm.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "tentatives")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tentative {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Double score;

	private Integer totalQuestions;

	private Integer bonnesReponses;

	private LocalDateTime datePassage;

	@ManyToOne
	@JoinColumn(name = "user_id", nullable = false)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private User user;

	@ManyToOne
	@JoinColumn(name = "cours_id", nullable = false)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Cours cours;

	@PrePersist
	void initializeDatePassage() {
		if (datePassage == null) {
			datePassage = LocalDateTime.now();
		}
	}
}
