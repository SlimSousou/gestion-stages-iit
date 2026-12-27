package tn.iit.stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.domain.Milestone;

public interface MilestoneRepository extends JpaRepository<Milestone, Long> {

	List<Milestone> findAllByInternship_IdOrderBySequenceOrderAsc(Long internshipId);

	java.util.Optional<Milestone> findByIdAndInternship_Id(Long id, Long internshipId);
}
