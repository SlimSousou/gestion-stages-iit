package tn.iit.stages.web.mvc;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.stages.service.InternshipService;
import tn.iit.stages.service.TeacherService;
import tn.iit.stages.service.StudentService;
import tn.iit.stages.service.CompanyService;
import tn.iit.stages.web.mvc.form.InternshipForm;
import tn.iit.stages.service.exception.DuplicateResourceException;
import tn.iit.stages.service.exception.BusinessRuleViolationException;
import tn.iit.stages.service.exception.ResourceNotFoundException;

@Controller
@RequestMapping("/admin/internships")
public class InternshipAdminController {

	private final InternshipService internshipService;
	private final TeacherService teacherService;
	private final StudentService studentService;
	private final CompanyService companyService;

	public InternshipAdminController(InternshipService internshipService, TeacherService teacherService,
			StudentService studentService, CompanyService companyService) {
		this.internshipService = internshipService;
		this.teacherService = teacherService;
		this.studentService = studentService;
		this.companyService = companyService;
	}

	@GetMapping
	public String list(Model model) {
		model.addAttribute("internships", internshipService.findAll());
		model.addAttribute("teachers", teacherService.findAll());
		model.addAttribute("statistics", internshipService.getStatistics());
		return "admin/internships/list";
	}

	@GetMapping("/new")
	public String createForm(Model model) {
		model.addAttribute("internshipForm", new InternshipForm());
		model.addAttribute("students", studentService.findAll());
		model.addAttribute("teachers", teacherService.findAll());
		model.addAttribute("companies", companyService.findAll());
		return "admin/internships/form";
	}

	@PostMapping
	public String create(@Valid @ModelAttribute("internshipForm") InternshipForm form,
			BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("students", studentService.findAll());
			model.addAttribute("teachers", teacherService.findAll());
			model.addAttribute("companies", companyService.findAll());
			return "admin/internships/form";
		}
		try {
			var internship = internshipService.create(form.getStudentId(), form.getCompanyId(), form.getTitle(),
					form.getAcademicYear(), form.getStartDate(), form.getEndDate());
			if (form.getTeacherId() != null) {
				internshipService.assignTeacherToStudent(form.getStudentId(), form.getTeacherId());
			}
			redirectAttributes.addFlashAttribute("successMessage", "Stage créé pour l'étudiant.");
			return "redirect:/admin/internships";
		} catch (DuplicateResourceException | BusinessRuleViolationException | ResourceNotFoundException exception) {
			model.addAttribute("students", studentService.findAll());
			model.addAttribute("teachers", teacherService.findAll());
			model.addAttribute("companies", companyService.findAll());
			bindingResult.reject("internship", exception.getMessage());
			return "admin/internships/form";
		}
	}

	@PostMapping("/{internshipId}/supervisor")
	public String assignSupervisor(@PathVariable Long internshipId, @RequestParam Long teacherId) {
		internshipService.assignTeacher(internshipId, teacherId);
		return "redirect:/admin/internships";
	}
}