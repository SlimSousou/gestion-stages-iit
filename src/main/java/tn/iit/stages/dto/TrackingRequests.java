package tn.iit.stages.dto;

import jakarta.validation.constraints.*;
import java.time.Instant;
import tn.iit.stages.domain.*;

public final class TrackingRequests {

	private TrackingRequests() {
	}

	public record Progress(@NotBlank @Size(max = 3000) String description,
			@Min(0) @Max(100) Integer progressPercentage) {
	}

	public record Link(@NotBlank @Size(max = 160) String title, @Size(max = 2000) String description,
			@NotBlank @Size(max = 2048) String url) {
	}

	public record Meeting(@NotNull Instant scheduledAt, @NotBlank @Size(max = 160) String agenda,
			@Size(max = 2000) String notes) {
	}

	public record Note(@NotNull ObservationType type, @NotBlank @Size(max = 3000) String content) {
	}

	public record Review(@NotNull MilestoneStatus decision, @Size(max = 2000) String feedback) {
	}

	public record StageChange(@NotNull InternshipStatus status) {
	}

	public record MeetingChange(@NotNull MeetingStatus status) {
	}
}
