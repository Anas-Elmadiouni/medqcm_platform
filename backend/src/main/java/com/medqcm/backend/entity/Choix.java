package com.medqcm.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "choix")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Choix {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(columnDefinition = "TEXT", nullable = false)
	private String texte;

	private boolean estCorrect;

	@ManyToOne
	@JoinColumn(name = "question_id", nullable = false)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Question question;
}
