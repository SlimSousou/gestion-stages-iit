package tn.iit.stages.domain;

import jakarta.persistence.*;
import java.time.Instant;
import tn.iit.stages.service.exception.BusinessRuleViolationException;

@Entity
@Table(name = "follow_up_meetings")
public class FollowUpMeeting extends TrackingEntry {

	@Column(nullable = false)
	private Instant scheduledAt;

	@Column(nullable = false, length = 160)
	private String agenda;

	@Column(nullable = true, length = 2000)
	private String notes;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private MeetingStatus status = MeetingStatus.SCHEDULED;

	protected FollowUpMeeting() {
	}

	public FollowUpMeeting(Internship internship, Instant scheduledAt, String agenda, String notes) {
		super(internship);
		this.scheduledAt = scheduledAt;
		this.agenda = agenda;
		this.notes = notes;
	}

	public void close(MeetingStatus decision) {
		if (status != MeetingStatus.SCHEDULED ||
				(decision != MeetingStatus.HELD && decision != MeetingStatus.CANCELLED)) {
			throw new BusinessRuleViolationException("Transition de réunion impossible.");
		}
		status = decision;
	}

	public Instant getScheduledAt() {
		return scheduledAt;
	}

	public String getAgenda() {
		return agenda;
	}

	public String getNotes() {
		return notes;
	}

	public MeetingStatus getStatus() {
		return status;
	}
}
