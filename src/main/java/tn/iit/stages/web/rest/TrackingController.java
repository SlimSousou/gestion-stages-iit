package tn.iit.stages.web.rest;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.iit.stages.dto.*;
import tn.iit.stages.dto.TrackingRequests.*;
import tn.iit.stages.service.*;
import tn.iit.stages.service.exception.ResourceNotFoundException;

@RestController
@RequestMapping("/api/v1")
public class TrackingController {

	private final TrackingService tracking;
	private final InternshipQueryService queries;

	public TrackingController(TrackingService tracking, InternshipQueryService queries) {
		this.tracking = tracking;
		this.queries = queries;
	}

	private static <T> ResponseEntity<T> created(Long id, T response) {
		var location = ServletUriComponentsBuilder.fromCurrentRequestUri().path("/{id}").buildAndExpand(id).toUri();
		return ResponseEntity.created(location).body(response);
	}

	@GetMapping("/students/{id}/internship")
	public InternshipResponse current(@RequestHeader("X-Demo-Actor") TrackingActor actor,
			@PathVariable Long id, @RequestParam(required = false) String academicYear) {
		return queries.current(actor, id, academicYear);
	}

	@GetMapping("/teachers/{id}/internships")
	public List<InternshipResponse> supervised(@RequestHeader("X-Demo-Actor") TrackingActor actor,
			@PathVariable Long id) {
		return queries.supervised(actor, id);
	}

	@GetMapping("/internships/{id}")
	public InternshipResponse detail(@RequestHeader("X-Demo-Actor") TrackingActor actor, @PathVariable Long id) {
		return queries.detail(actor, id);
	}

	@PatchMapping("/internships/{id}")
	public ResponseEntity<Void> transition(@RequestHeader("X-Demo-Actor") TrackingActor actor,
			@PathVariable Long id, @Valid @RequestBody StageChange body) {
		tracking.transition(actor, id, body.status());
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/internships/{id}/progress-updates")
	public List<ProgressUpdateResponse> progress(@RequestHeader("X-Demo-Actor") TrackingActor actor,
			@PathVariable Long id) {
		return tracking.progress(actor, id).stream().map(ProgressUpdateResponse::from).toList();
	}

	@GetMapping("/internships/{id}/progress-updates/{entryId}")
	public ProgressUpdateResponse progressEntry(@RequestHeader("X-Demo-Actor") TrackingActor actor,
			@PathVariable Long id, @PathVariable Long entryId) {
		return progress(actor, id).stream().filter(entry -> entry.id().equals(entryId))
				.findFirst().orElseThrow(() -> new ResourceNotFoundException("ProgressUpdate", entryId));
	}

	@PostMapping("/internships/{id}/progress-updates")
	public ResponseEntity<ProgressUpdateResponse> addProgressUpdate(@RequestHeader("X-Demo-Actor") TrackingActor actor,
			@PathVariable Long id, @Valid @RequestBody Progress body) {
		var entry = tracking.declare(actor, id, body.description(), body.progressPercentage());
		return created(entry.getId(), ProgressUpdateResponse.from(entry));
	}

	@GetMapping("/internships/{id}/deliverables")
	public List<DeliverableResponse> deliverables(@RequestHeader("X-Demo-Actor") TrackingActor actor,
			@PathVariable Long id) {
		return tracking.deliverables(actor, id).stream().map(DeliverableResponse::from).toList();
	}

	@GetMapping("/internships/{id}/deliverables/{entryId}")
	public DeliverableResponse deliverablesEntry(@RequestHeader("X-Demo-Actor") TrackingActor actor,
			@PathVariable Long id, @PathVariable Long entryId) {
		return deliverables(actor, id).stream().filter(entry -> entry.id().equals(entryId))
				.findFirst().orElseThrow(() -> new ResourceNotFoundException("Deliverable", entryId));
	}

	@PostMapping("/internships/{id}/deliverables")
	public ResponseEntity<DeliverableResponse> addDeliverable(@RequestHeader("X-Demo-Actor") TrackingActor actor,
			@PathVariable Long id, @Valid @RequestBody Link body) {
		var entry = tracking.deliver(actor, id, body.title(), body.description(), body.url());
		return created(entry.getId(), DeliverableResponse.from(entry));
	}

	@GetMapping("/internships/{id}/observations")
	public List<ObservationResponse> observations(@RequestHeader("X-Demo-Actor") TrackingActor actor,
			@PathVariable Long id) {
		return tracking.observations(actor, id).stream().map(ObservationResponse::from).toList();
	}

	@GetMapping("/internships/{id}/observations/{entryId}")
	public ObservationResponse observationsEntry(@RequestHeader("X-Demo-Actor") TrackingActor actor,
			@PathVariable Long id, @PathVariable Long entryId) {
		return observations(actor, id).stream().filter(entry -> entry.id().equals(entryId))
				.findFirst().orElseThrow(() -> new ResourceNotFoundException("Observation", entryId));
	}

	@PostMapping("/internships/{id}/observations")
	public ResponseEntity<ObservationResponse> addObservation(@RequestHeader("X-Demo-Actor") TrackingActor actor,
			@PathVariable Long id, @Valid @RequestBody Note body) {
		var entry = tracking.publish(actor, id, body.type(), body.content());
		return created(entry.getId(), ObservationResponse.from(entry));
	}

	@GetMapping("/internships/{id}/meetings")
	public List<FollowUpMeetingResponse> meetings(@RequestHeader("X-Demo-Actor") TrackingActor actor,
			@PathVariable Long id) {
		return tracking.meetings(actor, id).stream().map(FollowUpMeetingResponse::from).toList();
	}

	@GetMapping("/internships/{id}/meetings/{entryId}")
	public FollowUpMeetingResponse meetingsEntry(@RequestHeader("X-Demo-Actor") TrackingActor actor,
			@PathVariable Long id, @PathVariable Long entryId) {
		return meetings(actor, id).stream().filter(entry -> entry.id().equals(entryId))
				.findFirst().orElseThrow(() -> new ResourceNotFoundException("FollowUpMeeting", entryId));
	}

	@PostMapping("/internships/{id}/meetings")
	public ResponseEntity<FollowUpMeetingResponse> addFollowUpMeeting(@RequestHeader("X-Demo-Actor") TrackingActor actor,
			@PathVariable Long id, @Valid @RequestBody Meeting body) {
		var entry = tracking.schedule(actor, id, body.scheduledAt(), body.agenda(), body.notes());
		return created(entry.getId(), FollowUpMeetingResponse.from(entry));
	}

	@GetMapping("/internships/{id}/milestones")
	public List<MilestoneResponse> milestones(@RequestHeader("X-Demo-Actor") TrackingActor actor,
			@PathVariable Long id) {
		return tracking.milestones(actor, id).stream().map(MilestoneResponse::from).toList();
	}

	@PatchMapping("/internships/{id}/meetings/{meetingId}")
	public FollowUpMeetingResponse close(@RequestHeader("X-Demo-Actor") TrackingActor actor,
			@PathVariable Long id, @PathVariable Long meetingId, @Valid @RequestBody MeetingChange body) {
		return FollowUpMeetingResponse.from(tracking.close(actor, id, meetingId, body.status()));
	}

	@PostMapping("/internships/{id}/milestones/{step}/submissions")
	public MilestoneResponse submit(@RequestHeader("X-Demo-Actor") TrackingActor actor,
			@PathVariable Long id, @PathVariable Long step) {
		return MilestoneResponse.from(tracking.submit(actor, id, step));
	}

	@PostMapping("/internships/{id}/milestones/{step}/reviews")
	public MilestoneResponse review(@RequestHeader("X-Demo-Actor") TrackingActor actor,
			@PathVariable Long id, @PathVariable Long step, @Valid @RequestBody Review body) {
		return MilestoneResponse.from(tracking.review(actor, id, step, body.decision(), body.feedback()));
	}
}
