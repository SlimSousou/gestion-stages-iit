package tn.iit.stages.dto;

import tn.iit.stages.domain.FollowUpMeeting;
import java.time.Instant;
import tn.iit.stages.domain.MeetingStatus;

public record FollowUpMeetingResponse(Long id, Instant scheduledAt,
		String agenda,
		String notes,
		MeetingStatus status) {

	public static FollowUpMeetingResponse from(FollowUpMeeting entry) {
		return new FollowUpMeetingResponse(entry.getId(), entry.getScheduledAt(),
				entry.getAgenda(),
				entry.getNotes(),
				entry.getStatus());
	}
}
