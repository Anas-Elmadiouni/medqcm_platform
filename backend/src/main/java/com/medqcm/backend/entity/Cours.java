package com.medqcm.backend.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "cours")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cours {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String titre;

	private String pdfUrl;

	@Column(columnDefinition = "TEXT")
	private String contenuExtrait;

	@Column(columnDefinition = "TEXT")
	private String resumeAi;

	private LocalDateTime dateCreation;

	@ManyToOne
	@JoinColumn(name = "module_id", nullable = false)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Module module;

	@OneToMany(mappedBy = "cours", cascade = CascadeType.ALL)
	@Builder.Default
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private List<Question> questions = new ArrayList<>();

	@PrePersist
	void initializeDateCreation() {
		if (dateCreation == null) {
			dateCreation = LocalDateTime.now();
		}
	}
}
