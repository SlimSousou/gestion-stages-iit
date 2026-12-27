package tn.iit.stages;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.Test;
import tn.iit.stages.domain.Milestone;
import tn.iit.stages.domain.MilestoneStatus;
import tn.iit.stages.service.exception.BusinessRuleViolationException;

class MilestoneTests {

	@Test
	void reviewRequiresSubmissionAndActionableFeedback() {
		var step = new Milestone(null, "Rapport", 1, null);
		assertThatThrownBy(() -> step.review(MilestoneStatus.APPROVED, null))
				.isInstanceOf(BusinessRuleViolationException.class);
		step.submit();
		assertThatThrownBy(() -> step.review(MilestoneStatus.REVISION_REQUIRED, " "))
				.isInstanceOf(BusinessRuleViolationException.class);
	}
}
