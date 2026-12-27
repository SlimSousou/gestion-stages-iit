package tn.iit.stages.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "observations")
public class Observation extends TrackingEntry {

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private ObservationType type;

	@Column(nullable = false, length = 3000)
	private String content;

	@Column(nullable = false)
	private Instant createdAt = Instant.now();

	protected Observation() {
	}

	public Observation(Internship internship, ObservationType type, String content) {
		super(internship);
		this.type = type;
		this.content = content;
	}

	public ObservationType getType() {
		return type;
	}

	public String getContent() {
		return content;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
