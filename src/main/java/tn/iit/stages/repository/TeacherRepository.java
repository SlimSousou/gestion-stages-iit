package tn.iit.stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.domain.Teacher;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {

	List<Teacher> findAllByOrderByLastNameAscFirstNameAsc();

	boolean existsByEmailIgnoreCase(String email);

	boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}