package tn.iit.stages.web.mvc;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import tn.iit.stages.service.InternshipService;
import tn.iit.stages.service.TeacherService;

@Controller
@RequestMapping("/admin/internships")
public class InternshipAdminController {

	private final InternshipService internshipService;
	private final TeacherService teacherService;

	public InternshipAdminController(InternshipService internshipService, TeacherService teacherService) {
		this.internshipService = internshipService;
		this.teacherService = teacherService;
	}

	@GetMapping
	public String list(Model model) {
		model.addAttribute("internships", internshipService.findAll());
		model.addAttribute("teachers", teacherService.findAll());
		model.addAttribute("statistics", internshipService.getStatistics());
		return "admin/internships/list";
	}

	@PostMapping("/{internshipId}/supervisor")
	public String assignSupervisor(@PathVariable Long internshipId, @RequestParam Long teacherId) {
		internshipService.assignTeacher(internshipId, teacherId);
		return "redirect:/admin/internships";
	}
}