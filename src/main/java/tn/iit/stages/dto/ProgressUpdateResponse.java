package tn.iit.stages.dto;

import tn.iit.stages.domain.ProgressUpdate;
import java.time.Instant;

public record ProgressUpdateResponse(Long id, String description,
		Integer progressPercentage,
		Instant createdAt) {

	public static ProgressUpdateResponse from(ProgressUpdate entry) {
		return new ProgressUpdateResponse(entry.getId(), entry.getDescription(),
				entry.getProgressPercentage(),
				entry.getCreatedAt());
	}
}
