package tn.iit.stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.domain.FollowUpMeeting;

public interface FollowUpMeetingRepository extends JpaRepository<FollowUpMeeting, Long> {

	List<FollowUpMeeting> findAllByInternship_IdOrderByScheduledAtDescIdDesc(Long internshipId);

	java.util.Optional<FollowUpMeeting> findByIdAndInternship_Id(Long id, Long internshipId);
}
