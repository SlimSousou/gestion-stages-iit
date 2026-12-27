package tn.iit.stages.dto;

import tn.iit.stages.domain.Deliverable;
import java.time.Instant;

public record DeliverableResponse(Long id, String title,
		String description,
		String url,
		Instant submittedAt) {

	public static DeliverableResponse from(Deliverable entry) {
		return new DeliverableResponse(entry.getId(), entry.getTitle(),
				entry.getDescription(),
				entry.getUrl(),
				entry.getSubmittedAt());
	}
}
