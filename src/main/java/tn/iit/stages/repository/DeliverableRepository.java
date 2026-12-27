package tn.iit.stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.domain.Deliverable;

public interface DeliverableRepository extends JpaRepository<Deliverable, Long> {

	List<Deliverable> findAllByInternship_IdOrderByIdDesc(Long internshipId);
}
