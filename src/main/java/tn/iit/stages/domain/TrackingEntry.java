package tn.iit.stages.domain;

import jakarta.persistence.*;

@MappedSuperclass
public abstract class TrackingEntry {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "internship_id", nullable = false)
	private Internship internship;

	protected TrackingEntry() {
	}

	protected TrackingEntry(Internship internship) {
		this.internship = internship;
	}

	public Long getId() {
		return id;
	}

	public Internship getInternship() {
		return internship;
	}
}
