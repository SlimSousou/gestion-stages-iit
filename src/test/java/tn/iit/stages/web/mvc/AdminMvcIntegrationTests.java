package tn.iit.stages.web.mvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.domain.Internship;
import tn.iit.stages.service.CompanyService;
import tn.iit.stages.service.InternshipService;
import tn.iit.stages.service.StudentService;
import tn.iit.stages.service.TeacherService;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminMvcIntegrationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private StudentService studentService;

	@Autowired
	private TeacherService teacherService;

	@Autowired
	private CompanyService companyService;

	@Autowired
	private InternshipService internshipService;

	@Test
	void administrationPagesAreRendered() throws Exception {
		mockMvc.perform(get("/admin/students"))
				.andExpect(status().isOk())
				.andExpect(view().name("admin/students/list"));
		mockMvc.perform(get("/admin/teachers"))
				.andExpect(status().isOk())
				.andExpect(view().name("admin/teachers/list"));
		mockMvc.perform(get("/admin/companies"))
				.andExpect(status().isOk())
				.andExpect(view().name("admin/companies/list"));
	}

	@Test
	void studentCreateShowsValidationErrorAndPersistsValidForm() throws Exception {
		mockMvc.perform(post("/admin/students")
				.param("studentNumber", "")
				.param("firstName", "Ada")
				.param("lastName", "Lovelace")
				.param("email", "ada@example.com"))
				.andExpect(status().isOk())
				.andExpect(view().name("admin/students/form"))
				.andExpect(model().attributeHasFieldErrors("studentForm", "studentNumber"));

		mockMvc.perform(post("/admin/students")
				.param("studentNumber", "ST-201")
				.param("firstName", "Ada")
				.param("lastName", "Lovelace")
				.param("email", "ada@example.com"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/admin/students"));

		mockMvc.perform(post("/admin/students")
				.param("studentNumber", "ST-201")
				.param("firstName", "Ada")
				.param("lastName", "Lovelace")
				.param("email", "ada@example.com"))
				.andExpect(status().isOk())
				.andExpect(view().name("admin/students/form"))
				.andExpect(model().attributeHasErrors("studentForm"));
	}

	@Test
	void administratorCanCreateStageAndAssignTeacherToStudent() throws Exception {
		mockMvc.perform(get("/admin/internships/new"))
				.andExpect(status().isOk())
				.andExpect(view().name("admin/internships/form"));

		var student = studentService.create("ST-301", "Maya", "Ahmed", "maya@example.org");
		var teacher = teacherService.create("Karim", "Ben Salem", "karim@example.org");
		var company = companyService.create("Tech Horizon", "Sousse", "tech@example.org");

		mockMvc.perform(post("/admin/internships")
				.param("studentId", student.getId().toString())
				.param("companyId", company.getId().toString())
				.param("teacherId", teacher.getId().toString())
				.param("title", "Application commerciale")
				.param("academicYear", "2026-2027")
				.param("startDate", "2027-01-10")
				.param("endDate", "2027-06-30"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/admin/internships"));

		Internship stage = internshipService.findByStudent(student.getId()).get(0);
		assertThat(stage.getTitle()).isEqualTo("Application commerciale");
		assertThat(stage.getStudent().getAssignedTeacher().getId()).isEqualTo(teacher.getId());
		assertThat(stage.getTeacher().getId()).isEqualTo(teacher.getId());
	}

	@Test
	void teacherAndCompanyCreateFormsRejectInvalidValues() throws Exception {
		mockMvc.perform(post("/admin/teachers")
				.param("firstName", "")
				.param("lastName", "Hopper")
				.param("email", "not-an-email"))
				.andExpect(status().isOk())
				.andExpect(view().name("admin/teachers/form"))
				.andExpect(model().attributeHasFieldErrors("teacherForm", "firstName", "email"));

		mockMvc.perform(post("/admin/companies")
				.param("name", "")
				.param("address", "10 Main Street")
				.param("contactEmail", "not-an-email"))
				.andExpect(status().isOk())
				.andExpect(view().name("admin/companies/form"))
				.andExpect(model().attributeHasFieldErrors("companyForm", "name", "contactEmail"));
	}
}
