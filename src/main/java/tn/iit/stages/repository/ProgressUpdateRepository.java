package tn.iit.stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.domain.ProgressUpdate;

public interface ProgressUpdateRepository extends JpaRepository<ProgressUpdate, Long> {

	List<ProgressUpdate> findAllByInternship_IdOrderByIdDesc(Long internshipId);
}
