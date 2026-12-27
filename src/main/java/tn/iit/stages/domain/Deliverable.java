package tn.iit.stages.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "deliverables")
public class Deliverable extends TrackingEntry {

	@Column(nullable = false, length = 160)
	private String title;

	@Column(nullable = true, length = 2000)
	private String description;

	@Column(nullable = false, length = 2048)
	private String url;

	@Column(nullable = false)
	private Instant submittedAt = Instant.now();

	protected Deliverable() {
	}

	public Deliverable(Internship internship, String title, String description, String url) {
		super(internship);
		this.title = title;
		this.description = description;
		this.url = url;
	}

	public String getTitle() {
		return title;
	}

	public String getDescription() {
		return description;
	}

	public String getUrl() {
		return url;
	}

	public Instant getSubmittedAt() {
		return submittedAt;
	}
}
