package tn.iit.stages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.domain.Company;
import tn.iit.stages.domain.Student;
import tn.iit.stages.domain.Teacher;
import tn.iit.stages.service.exception.DuplicateResourceException;
import tn.iit.stages.service.exception.ResourceNotFoundException;

@SpringBootTest
@Transactional
class AdministrativeCrudIntegrationTests {

	@Autowired
	private StudentService studentService;

	@Autowired
	private TeacherService teacherService;

	@Autowired
	private CompanyService companyService;

	@Test
	void studentCanBeCreatedUpdatedAndDeletedAndUniqueFieldsAreCaseInsensitive() {
		Student student = studentService.create(" st-001 ", " Ada ", "Lovelace", "ADA@example.com");

		assertThat(student.getId()).isNotNull();
		assertThat(student.getStudentNumber()).isEqualTo("ST-001");
		assertThat(student.getEmail()).isEqualTo("ada@example.com");
		assertThat(studentService.findAll()).extracting(Student::getId).contains(student.getId());
		assertThatThrownBy(() -> studentService.create("ST-002", "Other", "Student", "ADA@EXAMPLE.COM"))
				.isInstanceOf(DuplicateResourceException.class);

		Student updated = studentService.update(student.getId(), "ST-001", "Ada", "Byron", "ada@example.com");
		assertThat(updated.getLastName()).isEqualTo("Byron");

		studentService.delete(student.getId());
		assertThatThrownBy(() -> studentService.findById(student.getId()))
				.isInstanceOf(ResourceNotFoundException.class);
	}

	@Test
	void teacherCanBeCreatedUpdatedAndDeletedAndEmailMustBeUnique() {
		Teacher teacher = teacherService.create("Grace", "Hopper", "grace@example.com");

		assertThat(teacher.getId()).isNotNull();
		assertThat(teacherService.findAll()).extracting(Teacher::getId).contains(teacher.getId());
		assertThatThrownBy(() -> teacherService.create("Other", "Teacher", "GRACE@example.com"))
				.isInstanceOf(DuplicateResourceException.class);

		Teacher updated = teacherService.update(teacher.getId(), "Grace", "Murray Hopper", "grace@example.com");
		assertThat(updated.getLastName()).isEqualTo("Murray Hopper");

		teacherService.delete(teacher.getId());
		assertThatThrownBy(() -> teacherService.findById(teacher.getId()))
				.isInstanceOf(ResourceNotFoundException.class);
	}

	@Test
	void companyCanBeCreatedUpdatedAndDeleted() {
		Company company = companyService.create(" Example Labs ", " 10 Main Street ", "contact@example.com");

		assertThat(company.getId()).isNotNull();
		assertThat(company.getName()).isEqualTo("Example Labs");
		assertThat(company.getAddress()).isEqualTo("10 Main Street");
		assertThat(companyService.findAll()).extracting(Company::getId).contains(company.getId());

		Company updated = companyService.update(company.getId(), "Example Group", null, " ");
		assertThat(updated.getName()).isEqualTo("Example Group");
		assertThat(updated.getAddress()).isNull();
		assertThat(updated.getContactEmail()).isNull();

		companyService.delete(company.getId());
		assertThatThrownBy(() -> companyService.findById(company.getId()))
				.isInstanceOf(ResourceNotFoundException.class);
	}
}