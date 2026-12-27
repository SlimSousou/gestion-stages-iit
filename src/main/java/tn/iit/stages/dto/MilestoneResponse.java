package tn.iit.stages.dto;

import tn.iit.stages.domain.Milestone;
import java.time.LocalDate;
import tn.iit.stages.domain.MilestoneStatus;

public record MilestoneResponse(Long id, String title,
		Integer sequenceOrder,
		LocalDate dueDate,
		MilestoneStatus status,
		String feedback) {

	public static MilestoneResponse from(Milestone entry) {
		return new MilestoneResponse(entry.getId(), entry.getTitle(),
				entry.getSequenceOrder(),
				entry.getDueDate(),
				entry.getStatus(),
				entry.getFeedback());
	}
}
