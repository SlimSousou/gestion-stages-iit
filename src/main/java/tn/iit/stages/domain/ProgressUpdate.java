package tn.iit.stages.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "progress_updates")
public class ProgressUpdate extends TrackingEntry {

	@Column(nullable = false, length = 3000)
	private String description;

	@Column(nullable = true)
	private Integer progressPercentage;

	@Column(nullable = false)
	private Instant createdAt = Instant.now();

	protected ProgressUpdate() {
	}

	public ProgressUpdate(Internship internship, String description, Integer progressPercentage) {
		super(internship);
		this.description = description;
		this.progressPercentage = progressPercentage;
	}

	public String getDescription() {
		return description;
	}

	public Integer getProgressPercentage() {
		return progressPercentage;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
