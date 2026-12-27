package tn.iit.stages.service;

import static org.assertj.core.api.Assertions.*;
import static tn.iit.stages.domain.InternshipStatus.*;
import static tn.iit.stages.domain.MilestoneStatus.*;
import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.TrackingFixture;
import tn.iit.stages.domain.*;
import tn.iit.stages.service.exception.*;

@SpringBootTest
@Transactional
class TrackingIntegrationTests extends TrackingFixture {

	@Test
	void persistsHistoryAcrossRoles() {
		tracking.transition(teacher, id, IN_PROGRESS);
		tracking.declare(student, id, "Analyse", 10);
		tracking.declare(student, id, "Code", null);
		tracking.deliver(student, id, "Rapport", null, "https://example.org");
		tracking.publish(teacher, id, ObservationType.RECOMMENDATION, "Tester");
		var meeting = tracking.schedule(teacher, id, Instant.now(), "Point", null);
		tracking.close(teacher, id, meeting.getId(), MeetingStatus.HELD);
		em.flush();
		em.clear();
		assertThat(tracking.progress(teacher, id)).extracting(ProgressUpdate::getDescription).containsExactly("Code", "Analyse");
		assertThat(tracking.deliverables(teacher, id)).singleElement().extracting(Deliverable::getTitle).isEqualTo("Rapport");
		assertThat(tracking.observations(student, id)).hasSize(1);
		assertThat(tracking.meetings(student, id).get(0).getStatus()).isEqualTo(MeetingStatus.HELD);
		assertThatThrownBy(() -> tracking.close(teacher, id, meeting.getId(), MeetingStatus.CANCELLED))
				.isInstanceOf(BusinessRuleViolationException.class);
	}

	@Test
	void onlyApprovedStepsPermitCompletion() {
		tracking.transition(teacher, id, IN_PROGRESS);
		assertThatThrownBy(() -> tracking.transition(teacher, id, COMPLETED)).isInstanceOf(BusinessRuleViolationException.class);
		var steps = tracking.milestones(student, id);
		assertThat(steps).hasSize(2);
		for (var step : steps) {
			Long key = step.getId();
			tracking.submit(student, id, key);
			tracking.review(teacher, id, key, REVISION_REQUIRED, "Corriger");
			tracking.submit(student, id, key);
			tracking.review(teacher, id, key, APPROVED, null);
			assertThatThrownBy(() -> tracking.submit(student, id, key)).isInstanceOf(BusinessRuleViolationException.class);
		}
		tracking.transition(teacher, id, COMPLETED);
		em.flush();
		em.clear();
		assertThat(tracking.detail(student, id).getStatus()).isEqualTo(COMPLETED);
		assertThatThrownBy(() -> tracking.transition(teacher, id, CANCELLED)).isInstanceOf(BusinessRuleViolationException.class);
	}

	@Test
	void rejectsInvalidInputAndActors() {
		assertThatThrownBy(() -> tracking.declare(student, id, "Test", 0)).isInstanceOf(BusinessRuleViolationException.class);
		assertThatThrownBy(() -> tracking.detail(new TrackingActor(TrackingActor.Role.TEACHER, -1L), id))
				.isInstanceOf(TrackingAccessException.class);
		tracking.transition(teacher, id, IN_PROGRESS);
		assertThatThrownBy(() -> tracking.declare(student, id, "Test", 101)).isInstanceOf(ConstraintViolationException.class);
		assertThatThrownBy(() -> tracking.deliver(student, id, "Test", null, "javascript:alert(1)"))
				.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> tracking.submit(student, id, -1L)).isInstanceOf(ResourceNotFoundException.class);
		tracking.transition(teacher, id, CANCELLED);
		assertThatThrownBy(() -> tracking.publish(teacher, id, ObservationType.OBSERVATION, "Test"))
				.isInstanceOf(BusinessRuleViolationException.class);
	}
}
