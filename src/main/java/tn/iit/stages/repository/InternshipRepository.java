package tn.iit.stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.domain.Internship;
import tn.iit.stages.domain.InternshipStatus;

public interface InternshipRepository extends JpaRepository<Internship, Long> {

	@org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
	java.util.Optional<Internship> findForUpdateById(Long id);

	List<Internship> findByMilestonesIsEmpty();

	@EntityGraph(attributePaths = { "student", "company", "teacher" })
	List<Internship> findAllByOrderByAcademicYearDescStartDateAsc();

	@EntityGraph(attributePaths = { "student", "student.assignedTeacher", "company", "teacher" })
	List<Internship> findAllByStudent_IdOrderByStartDateDesc(Long studentId);

	List<Internship> findAllByTeacher_IdOrderByStartDateDesc(Long teacherId);

	boolean existsByStudent_IdAndAcademicYear(Long studentId, String academicYear);

	boolean existsByStudent_Id(Long studentId);

	boolean existsByCompany_Id(Long companyId);

	boolean existsByTeacher_Id(Long teacherId);

	long countByStatus(InternshipStatus status);

	long countByTeacherIsNull();
}