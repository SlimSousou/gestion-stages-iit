package tn.iit.stages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import tn.iit.stages.domain.Company;
import tn.iit.stages.domain.Internship;
import tn.iit.stages.domain.InternshipStatus;
import tn.iit.stages.domain.Student;
import tn.iit.stages.domain.Teacher;
import tn.iit.stages.service.dto.InternshipStatistics;
import tn.iit.stages.service.exception.BusinessRuleViolationException;
import tn.iit.stages.service.exception.DuplicateResourceException;
import tn.iit.stages.service.exception.ResourceInUseException;
import tn.iit.stages.service.exception.ResourceNotFoundException;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class InternshipAssignmentIntegrationTests {

	@Autowired
	private InternshipService internshipService;

	@Autowired
	private StudentService studentService;

	@Autowired
	private TeacherService teacherService;

	@Autowired
	private CompanyService companyService;

	@Autowired
	private MockMvc mockMvc;

	@Test
	void internshipCanBeCreatedAssignedAndQueriedByStudentAndTeacher() {
		Student student = createStudent("ST-101", "student101@example.com");
		Teacher teacher = teacherService.create("Alan", "Turing", "alan@example.com");
		Company company = companyService.create("Analytical Engines", null, null);

		Internship internship = createInternship(student, company, "2026-2027");
		Internship laterInternship = createInternship(student, company, "2027-2028");

		assertThat(internship.getId()).isNotNull();
		assertThat(internship.getStatus()).isEqualTo(InternshipStatus.PLANNED);
		assertThat(internship.getTeacher()).isNull();
		assertThat(internshipService.findByStudent(student.getId()))
				.extracting(Internship::getId).containsExactlyInAnyOrder(internship.getId(), laterInternship.getId());

		Internship assigned = internshipService.assignTeacher(internship.getId(), teacher.getId());
		assertThat(assigned.getTeacher().getId()).isEqualTo(teacher.getId());
		assertThat(assigned.getStudent().getAssignedTeacher().getId()).isEqualTo(teacher.getId());
		assertThat(internshipService.findById(laterInternship.getId()).getTeacher().getId()).isEqualTo(teacher.getId());
		assertThat(internshipService.findByTeacher(teacher.getId()))
				.extracting(Internship::getId).containsExactlyInAnyOrder(internship.getId(), laterInternship.getId());
	}

	@Test
	void administratorCanAssignTeacherFromStudentPageAndBeforeAnyInternshipExists() throws Exception {
		Student student = createStudent("ST-106", "student106@example.com");
		Teacher teacher = teacherService.create("Margaret", "Hamilton", "margaret@example.com");
		Company company = companyService.create("Moon Software", null, null);
		Internship internship = createInternship(student, company, "2026-2027");

		mockMvc.perform(post("/admin/students/{id}/assign-teacher", student.getId())
				.param("teacherId", teacher.getId().toString()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/admin/students"));

		Internship assigned = internshipService.findById(internship.getId());
		assertThat(assigned.getStudent().getId()).isEqualTo(student.getId());
		assertThat(assigned.getStudent().getAssignedTeacher().getId()).isEqualTo(teacher.getId());
		assertThat(assigned.getTeacher().getId()).isEqualTo(teacher.getId());

		Student studentWithoutInternship = createStudent("ST-107", "student107@example.com");
		Student assignedWithoutStage = studentService.assignTeacher(studentWithoutInternship.getId(), teacher.getId());
		assertThat(assignedWithoutStage.getAssignedTeacher().getId()).isEqualTo(teacher.getId());
		assertThat(internshipService.findByStudent(studentWithoutInternship.getId())).isEmpty();
	}

	@Test
	void studentCanHaveOnlyOneInternshipPerAcademicYear() {
		Student student = createStudent("ST-102", "student102@example.com");
		Company company = companyService.create("First Company", null, null);
		createInternship(student, company, "2026-2027");

		assertThatThrownBy(() -> internshipService.create(student.getId(), company.getId(), "Second internship",
				"2026-2027", LocalDate.of(2027, 1, 1), LocalDate.of(2027, 6, 1)))
				.isInstanceOf(DuplicateResourceException.class);
	}

	@Test
	void rejectsInvalidDatesAndUnknownReferences() {
		Student student = createStudent("ST-103", "student103@example.com");
		Company company = companyService.create("Date Check Ltd", null, null);

		assertThatThrownBy(() -> internshipService.create(student.getId(), company.getId(), "Invalid dates",
				"2026-2027", LocalDate.of(2027, 6, 1), LocalDate.of(2027, 1, 1)))
				.isInstanceOf(BusinessRuleViolationException.class);
		assertThatThrownBy(() -> internshipService.create(-1L, company.getId(), "Unknown student",
				"2026-2027", LocalDate.of(2027, 1, 1), LocalDate.of(2027, 6, 1)))
				.isInstanceOf(ResourceNotFoundException.class);
		assertThatThrownBy(() -> internshipService.assignTeacher(-1L, -1L))
				.isInstanceOf(ResourceNotFoundException.class);
	}

	@Test
	void statisticsCountStatusesAndUnassignedInternships() {
		Student student = createStudent("ST-104", "student104@example.com");
		Company company = companyService.create("Statistics Ltd", null, null);
		createInternship(student, company, "2026-2027");

		InternshipStatistics statistics = internshipService.getStatistics();

		assertThat(statistics.total()).isGreaterThanOrEqualTo(1);
		assertThat(statistics.planned()).isGreaterThanOrEqualTo(1);
		assertThat(statistics.withoutSupervisor()).isGreaterThanOrEqualTo(1);
	}

	@Test
	void referencedStudentTeacherAndCompanyCannotBeDeleted() {
		Student student = createStudent("ST-105", "student105@example.com");
		Teacher teacher = teacherService.create("Katherine", "Johnson", "katherine@example.com");
		Company company = companyService.create("Orbital Research", null, null);
		Internship internship = createInternship(student, company, "2026-2027");
		internshipService.assignTeacher(internship.getId(), teacher.getId());

		assertThatThrownBy(() -> studentService.delete(student.getId()))
				.isInstanceOf(ResourceInUseException.class);
		assertThatThrownBy(() -> teacherService.delete(teacher.getId()))
				.isInstanceOf(ResourceInUseException.class);
		assertThatThrownBy(() -> companyService.delete(company.getId()))
				.isInstanceOf(ResourceInUseException.class);
	}

	@Test
	void administrationPageShowsInternshipStatisticsAndCanAssignSupervisor() throws Exception {
		Student student = createStudent("ST-106", "student106@example.com");
		Teacher teacher = teacherService.create("Dorothy", "Vaughan", "dorothy@example.com");
		Company company = companyService.create("Computing Services", null, null);
		Internship internship = createInternship(student, company, "2026-2027");

		mockMvc.perform(get("/admin/internships"))
				.andExpect(status().isOk())
				.andExpect(view().name("admin/internships/list"))
				.andExpect(model().attributeExists("internships", "teachers", "statistics"));

		mockMvc.perform(post("/admin/internships/{internshipId}/supervisor", internship.getId())
					.param("teacherId", teacher.getId().toString()))
				.andExpect(status().is3xxRedirection())
				.andExpect(view().name("redirect:/admin/internships"));
		assertThat(internshipService.findById(internship.getId()).getTeacher().getId()).isEqualTo(teacher.getId());
	}

	private Student createStudent(String studentNumber, String email) {
		return studentService.create(studentNumber, "Test", "Student", email);
	}

	private Internship createInternship(Student student, Company company, String academicYear) {
		return internshipService.create(student.getId(), company.getId(), "Software internship", academicYear,
				LocalDate.of(2027, 1, 1), LocalDate.of(2027, 6, 1));
	}
}