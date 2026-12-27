package tn.iit.stages.service;

import java.net.URI;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import jakarta.validation.constraints.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import tn.iit.stages.domain.*;
import tn.iit.stages.repository.*;
import tn.iit.stages.service.TrackingActor.Role;
import tn.iit.stages.service.exception.BusinessRuleViolationException;
import tn.iit.stages.service.exception.ResourceNotFoundException;
import tn.iit.stages.service.exception.TrackingAccessException;

@Service
@Validated
@Transactional(readOnly = true)
public class TrackingService {

	private final InternshipService internships;
	private final InternshipRepository stages;
	private final ProgressUpdateRepository progress;
	private final DeliverableRepository deliverables;
	private final ObservationRepository observations;
	private final FollowUpMeetingRepository meetings;
	private final MilestoneRepository milestones;

	public TrackingService(InternshipService internships, InternshipRepository stages,
			ProgressUpdateRepository progress, DeliverableRepository deliverables,
			ObservationRepository observations, FollowUpMeetingRepository meetings, MilestoneRepository milestones) {
		this.internships = internships;
		this.stages = stages;
		this.progress = progress;
		this.deliverables = deliverables;
		this.observations = observations;
		this.meetings = meetings;
		this.milestones = milestones;
	}

	public Internship current(TrackingActor actor, Long studentId, String year) {
		actor.require(Role.STUDENT, studentId);
		LocalDate today = LocalDate.now(ZoneOffset.UTC);
		int start = today.getYear() - (today.getMonthValue() < 9 ? 1 : 0);
		String activeYear = year == null ? start + "-" + (start + 1) : year;
		return internships.findByStudent(studentId).stream()
				.filter(stage -> activeYear.equals(stage.getAcademicYear()))
				.findFirst().orElseThrow(() -> new ResourceNotFoundException("Stage " + activeYear, studentId));
	}

	public List<Internship> supervised(TrackingActor actor, Long teacherId) {
		actor.require(Role.TEACHER, teacherId);
		return internships.findByTeacher(teacherId);
	}

	public Internship detail(TrackingActor actor, Long id) {
		Internship stage = internships.findById(id);
		actor.check(stage);
		return stage;
	}

	private Internship writable(TrackingActor actor, Long id, Role role) {
		if (actor.role() != role) {
			throw new TrackingAccessException();
		}
		Internship stage = stages.findForUpdateById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Stage", id));
		actor.check(stage);
		if (stage.getStatus() == InternshipStatus.CANCELLED || stage.getStatus() == InternshipStatus.COMPLETED) {
			throw new BusinessRuleViolationException("Ce stage est clos.");
		}
		return stage;
	}

	private Internship active(TrackingActor actor, Long id, Role role) {
		Internship stage = writable(actor, id, role);
		if (stage.getStatus() != InternshipStatus.IN_PROGRESS) {
			throw new BusinessRuleViolationException("Le stage doit être en cours.");
		}
		return stage;
	}

	@Transactional
	public Internship transition(TrackingActor actor, Long id, @NotNull InternshipStatus status) {
		Internship stage = writable(actor, id, Role.TEACHER);
		stage.transitionTo(status);
		return stage;
	}

	public List<ProgressUpdate> progress(TrackingActor actor, Long id) {
		detail(actor, id);
		return progress.findAllByInternship_IdOrderByIdDesc(id);
	}

	public List<Deliverable> deliverables(TrackingActor actor, Long id) {
		detail(actor, id);
		return deliverables.findAllByInternship_IdOrderByIdDesc(id);
	}

	public List<Observation> observations(TrackingActor actor, Long id) {
		detail(actor, id);
		return observations.findAllByInternship_IdOrderByIdDesc(id);
	}

	public List<FollowUpMeeting> meetings(TrackingActor actor, Long id) {
		detail(actor, id);
		return meetings.findAllByInternship_IdOrderByScheduledAtDescIdDesc(id);
	}

	public List<Milestone> milestones(TrackingActor actor, Long id) {
		detail(actor, id);
		return milestones.findAllByInternship_IdOrderBySequenceOrderAsc(id);
	}

	@Transactional
	public ProgressUpdate declare(TrackingActor actor, Long id, @NotBlank @Size(max = 3000) String description,
			@Min(0) @Max(100) Integer percentage) {
		return progress.save(new ProgressUpdate(active(actor, id, Role.STUDENT), description.trim(), percentage));
	}

	@Transactional
	public Deliverable deliver(TrackingActor actor, Long id, @NotBlank @Size(max = 160) String title,
			@Size(max = 2000) String description, @NotBlank @Size(max = 2048) String url) {
		Internship stage = active(actor, id, Role.STUDENT);
		URI link = URI.create(url);
		if (link.getHost() == null || link.getUserInfo() != null || link.getPort() > 65535 ||
				!("https".equalsIgnoreCase(link.getScheme()) || "http".equalsIgnoreCase(link.getScheme()))) {
			throw new IllegalArgumentException("Lien HTTP ou HTTPS attendu.");
		}
		return deliverables.save(new Deliverable(stage, title.trim(), description, url));
	}

	@Transactional
	public Observation publish(TrackingActor actor, Long id, @NotNull ObservationType type,
			@NotBlank @Size(max = 3000) String content) {
		return observations.save(new Observation(writable(actor, id, Role.TEACHER), type, content.trim()));
	}

	@Transactional
	public FollowUpMeeting schedule(TrackingActor actor, Long id, @NotNull Instant scheduledAt,
			@NotBlank @Size(max = 160) String agenda, @Size(max = 2000) String notes) {
		return meetings.save(new FollowUpMeeting(writable(actor, id, Role.TEACHER), scheduledAt, agenda.trim(), notes));
	}

	@Transactional
	public FollowUpMeeting close(TrackingActor actor, Long id, Long meetingId, @NotNull MeetingStatus status) {
		writable(actor, id, Role.TEACHER);
		FollowUpMeeting meeting = meetings.findByIdAndInternship_Id(meetingId, id)
				.orElseThrow(() -> new ResourceNotFoundException("Réunion", meetingId));
		meeting.close(status);
		return meeting;
	}

	private Milestone milestone(Long id, Long milestoneId) {
		return milestones.findByIdAndInternship_Id(milestoneId, id)
				.orElseThrow(() -> new ResourceNotFoundException("Étape", milestoneId));
	}

	@Transactional
	public Milestone submit(TrackingActor actor, Long id, Long milestoneId) {
		active(actor, id, Role.STUDENT);
		Milestone step = milestone(id, milestoneId);
		step.submit();
		return step;
	}

	@Transactional
	public Milestone review(TrackingActor actor, Long id, Long milestoneId, @NotNull MilestoneStatus decision,
			@Size(max = 2000) String feedback) {
		active(actor, id, Role.TEACHER);
		Milestone step = milestone(id, milestoneId);
		step.review(decision, feedback);
		return step;
	}
}
