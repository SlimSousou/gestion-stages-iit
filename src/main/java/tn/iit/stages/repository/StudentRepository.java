package tn.iit.stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.domain.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {

	@EntityGraph(attributePaths = { "assignedTeacher" })
	List<Student> findAllByOrderByLastNameAscFirstNameAsc();

	boolean existsByStudentNumberIgnoreCase(String studentNumber);

	boolean existsByStudentNumberIgnoreCaseAndIdNot(String studentNumber, Long id);

	boolean existsByEmailIgnoreCase(String email);

	boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

	boolean existsByAssignedTeacher_Id(Long teacherId);
}