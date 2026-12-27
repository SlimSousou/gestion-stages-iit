package tn.iit.stages;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import tn.iit.stages.service.*;
import tn.iit.stages.service.TrackingActor.Role;

public abstract class TrackingFixture {

	@Autowired protected TrackingService tracking;
	@Autowired protected InternshipService internships;
	@Autowired protected EntityManager em;
	@Autowired private StudentService students;
	@Autowired private TeacherService teachers;
	@Autowired private CompanyService companies;
	protected Long id;
	protected TrackingActor student;
	protected TrackingActor teacher;

	@BeforeEach
	void prepare() {
		student = new TrackingActor(Role.STUDENT, students.create("S77", "Test", "Student", "s77@example.org").getId());
		teacher = new TrackingActor(Role.TEACHER, teachers.create("Test", "Teacher", "t77@example.org").getId());
		Long company = companies.create("Demo", null, null).getId();
		id = internships.create(student.id(), company, "Stage", "2026-2027",
				LocalDate.of(2027, 1, 1), LocalDate.of(2027, 5, 31)).getId();
		internships.assignTeacher(id, teacher.id());
		em.flush();
		em.clear();
	}
}
