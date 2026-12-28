package tn.iit.stages.web.mvc;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.stages.domain.Student;
import tn.iit.stages.service.InternshipService;
import tn.iit.stages.service.StudentService;
import tn.iit.stages.service.TeacherService;
import tn.iit.stages.service.exception.DuplicateResourceException;
import tn.iit.stages.service.exception.BusinessRuleViolationException;
import tn.iit.stages.service.exception.ResourceInUseException;
import tn.iit.stages.service.exception.ResourceNotFoundException;
import tn.iit.stages.web.mvc.form.StudentForm;

@Controller
@RequestMapping("/admin/students")
public class StudentAdminController {

	private final StudentService studentService;
	private final InternshipService internshipService;
	private final TeacherService teacherService;

	public StudentAdminController(StudentService studentService, InternshipService internshipService,
			TeacherService teacherService) {
		this.studentService = studentService;
		this.internshipService = internshipService;
		this.teacherService = teacherService;
	}

	@GetMapping
	public String list(Model model) {
		model.addAttribute("students", studentService.findAll());
		model.addAttribute("teachers", teacherService.findAll());
		return "admin/students/list";
	}

	@GetMapping("/new")
	public String createForm(Model model) {
		model.addAttribute("studentForm", new StudentForm());
		return "admin/students/form";
	}

	@PostMapping
	public String create(@Valid @ModelAttribute("studentForm") StudentForm form,
			BindingResult bindingResult, RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			return "admin/students/form";
		}
		try {
			studentService.create(form.getStudentNumber(), form.getFirstName(), form.getLastName(), form.getEmail());
			redirectAttributes.addFlashAttribute("successMessage", "Étudiant créé avec succès.");
			return "redirect:/admin/students";
		} catch (DuplicateResourceException exception) {
			bindingResult.reject("duplicate", exception.getMessage());
			return "admin/students/form";
		}
	}

	@GetMapping("/{id}/edit")
	public String editForm(@PathVariable Long id, Model model) {
		Student student = studentService.findById(id);
		StudentForm form = new StudentForm();
		form.setStudentNumber(student.getStudentNumber());
		form.setFirstName(student.getFirstName());
		form.setLastName(student.getLastName());
		form.setEmail(student.getEmail());
		model.addAttribute("studentForm", form);
		model.addAttribute("studentId", id);
		return "admin/students/form";
	}

	@PostMapping("/{id}")
	public String update(@PathVariable Long id, @Valid @ModelAttribute("studentForm") StudentForm form,
			BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("studentId", id);
			return "admin/students/form";
		}
		try {
			studentService.update(id, form.getStudentNumber(), form.getFirstName(), form.getLastName(), form.getEmail());
			redirectAttributes.addFlashAttribute("successMessage", "Étudiant modifié avec succès.");
			return "redirect:/admin/students";
		} catch (DuplicateResourceException exception) {
			model.addAttribute("studentId", id);
			bindingResult.reject("duplicate", exception.getMessage());
			return "admin/students/form";
		}
	}

	@PostMapping("/{id}/assign-teacher")
	public String assignTeacher(@PathVariable Long id, @RequestParam Long teacherId,
			RedirectAttributes redirectAttributes) {
		try {
			Student student = studentService.assignTeacher(id, teacherId);
			redirectAttributes.addFlashAttribute("successMessage",
					"Enseignant affecté à l'étudiant " + student.getFirstName() + " " + student.getLastName() + ".");
		} catch (BusinessRuleViolationException | ResourceNotFoundException exception) {
			redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
		}
		return "redirect:/admin/students";
	}

	@PostMapping("/{id}/delete")
	public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			studentService.delete(id);
			redirectAttributes.addFlashAttribute("successMessage", "Étudiant supprimé avec succès.");
		} catch (ResourceInUseException exception) {
			redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
		}
		return "redirect:/admin/students";
	}
}
