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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.stages.domain.Teacher;
import tn.iit.stages.service.TeacherService;
import tn.iit.stages.service.exception.DuplicateResourceException;
import tn.iit.stages.service.exception.ResourceInUseException;
import tn.iit.stages.web.mvc.form.TeacherForm;

@Controller
@RequestMapping("/admin/teachers")
public class TeacherAdminController {

	private final TeacherService teacherService;

	public TeacherAdminController(TeacherService teacherService) {
		this.teacherService = teacherService;
	}

	@GetMapping
	public String list(Model model) {
		model.addAttribute("teachers", teacherService.findAll());
		return "admin/teachers/list";
	}

	@GetMapping("/new")
	public String createForm(Model model) {
		model.addAttribute("teacherForm", new TeacherForm());
		return "admin/teachers/form";
	}

	@PostMapping
	public String create(@Valid @ModelAttribute("teacherForm") TeacherForm form,
			BindingResult bindingResult, RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			return "admin/teachers/form";
		}
		try {
			teacherService.create(form.getFirstName(), form.getLastName(), form.getEmail());
			redirectAttributes.addFlashAttribute("successMessage", "Enseignant créé avec succès.");
			return "redirect:/admin/teachers";
		} catch (DuplicateResourceException exception) {
			bindingResult.reject("duplicate", exception.getMessage());
			return "admin/teachers/form";
		}
	}

	@GetMapping("/{id}/edit")
	public String editForm(@PathVariable Long id, Model model) {
		Teacher teacher = teacherService.findById(id);
		TeacherForm form = new TeacherForm();
		form.setFirstName(teacher.getFirstName());
		form.setLastName(teacher.getLastName());
		form.setEmail(teacher.getEmail());
		model.addAttribute("teacherForm", form);
		model.addAttribute("teacherId", id);
		return "admin/teachers/form";
	}

	@PostMapping("/{id}")
	public String update(@PathVariable Long id, @Valid @ModelAttribute("teacherForm") TeacherForm form,
			BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("teacherId", id);
			return "admin/teachers/form";
		}
		try {
			teacherService.update(id, form.getFirstName(), form.getLastName(), form.getEmail());
			redirectAttributes.addFlashAttribute("successMessage", "Enseignant modifié avec succès.");
			return "redirect:/admin/teachers";
		} catch (DuplicateResourceException exception) {
			model.addAttribute("teacherId", id);
			bindingResult.reject("duplicate", exception.getMessage());
			return "admin/teachers/form";
		}
	}

	@PostMapping("/{id}/delete")
	public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			teacherService.delete(id);
			redirectAttributes.addFlashAttribute("successMessage", "Enseignant supprimé avec succès.");
		} catch (ResourceInUseException exception) {
			redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
		}
		return "redirect:/admin/teachers";
	}
}
