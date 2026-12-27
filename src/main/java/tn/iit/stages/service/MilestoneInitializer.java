package tn.iit.stages.service;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.domain.Internship;
import tn.iit.stages.repository.InternshipRepository;

@Component
public class MilestoneInitializer implements ApplicationRunner {

	private final InternshipRepository internships;

	public MilestoneInitializer(InternshipRepository internships) {
		this.internships = internships;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		internships.findByMilestonesIsEmpty().forEach(Internship::initializeMilestones);
	}
}
