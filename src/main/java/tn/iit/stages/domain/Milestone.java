package tn.iit.stages.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import tn.iit.stages.service.exception.BusinessRuleViolationException;

@Entity
@Table(name = "milestones", uniqueConstraints = @UniqueConstraint(columnNames = { "internship_id", "sequence_order" }))
public class Milestone extends TrackingEntry {

	@Column(nullable = false, length = 160)
	private String title;

	@Column(name = "sequence_order", nullable = false)
	private Integer sequenceOrder;

	@Column(nullable = false)
	private LocalDate dueDate;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private MilestoneStatus status = MilestoneStatus.PENDING;

	@Column(nullable = true, length = 2000)
	private String feedback;

	protected Milestone() {
	}

	public Milestone(Internship internship, String title, Integer sequenceOrder, LocalDate dueDate) {
		super(internship);
		this.title = title;
		this.sequenceOrder = sequenceOrder;
		this.dueDate = dueDate;
	}

	public void submit() {
		if (status != MilestoneStatus.PENDING && status != MilestoneStatus.REVISION_REQUIRED) {
			throw new BusinessRuleViolationException("Cette étape ne peut plus être soumise.");
		}
		status = MilestoneStatus.SUBMITTED;
	}

	public void review(MilestoneStatus decision, String feedback) {
		if (status != MilestoneStatus.SUBMITTED ||
				(decision != MilestoneStatus.APPROVED && decision != MilestoneStatus.REVISION_REQUIRED)) {
			throw new BusinessRuleViolationException("Décision impossible pour cette étape.");
		}
		if (decision == MilestoneStatus.REVISION_REQUIRED && (feedback == null || feedback.isBlank())) {
			throw new BusinessRuleViolationException("Précisez les corrections attendues.");
		}
		this.feedback = feedback;
		status = decision;
	}

	public String getTitle() {
		return title;
	}

	public Integer getSequenceOrder() {
		return sequenceOrder;
	}

	public LocalDate getDueDate() {
		return dueDate;
	}

	public MilestoneStatus getStatus() {
		return status;
	}

	public String getFeedback() {
		return feedback;
	}
}
