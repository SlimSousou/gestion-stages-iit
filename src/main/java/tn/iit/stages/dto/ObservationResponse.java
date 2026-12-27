package tn.iit.stages.dto;

import tn.iit.stages.domain.Observation;
import tn.iit.stages.domain.ObservationType;
import java.time.Instant;

public record ObservationResponse(Long id, ObservationType type,
		String content,
		Instant createdAt) {

	public static ObservationResponse from(Observation entry) {
		return new ObservationResponse(entry.getId(), entry.getType(),
				entry.getContent(),
				entry.getCreatedAt());
	}
}
