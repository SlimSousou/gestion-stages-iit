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
import tn.iit.stages.domain.Company;
import tn.iit.stages.service.CompanyService;
import tn.iit.stages.service.exception.ResourceInUseException;
import tn.iit.stages.web.mvc.form.CompanyForm;

@Controller
@RequestMapping("/admin/companies")
public class CompanyAdminController {

	private final CompanyService companyService;

	public CompanyAdminController(CompanyService companyService) {
		this.companyService = companyService;
	}

	@GetMapping
	public String list(Model model) {
		model.addAttribute("companies", companyService.findAll());
		return "admin/companies/list";
	}

	@GetMapping("/new")
	public String createForm(Model model) {
		model.addAttribute("companyForm", new CompanyForm());
		return "admin/companies/form";
	}

	@PostMapping
	public String create(@Valid @ModelAttribute("companyForm") CompanyForm form,
			BindingResult bindingResult, RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			return "admin/companies/form";
		}
		companyService.create(form.getName(), form.getAddress(), form.getContactEmail());
		redirectAttributes.addFlashAttribute("successMessage", "Entreprise créée avec succès.");
		return "redirect:/admin/companies";
	}

	@GetMapping("/{id}/edit")
	public String editForm(@PathVariable Long id, Model model) {
		Company company = companyService.findById(id);
		CompanyForm form = new CompanyForm();
		form.setName(company.getName());
		form.setAddress(company.getAddress());
		form.setContactEmail(company.getContactEmail());
		model.addAttribute("companyForm", form);
		model.addAttribute("companyId", id);
		return "admin/companies/form";
	}

	@PostMapping("/{id}")
	public String update(@PathVariable Long id, @Valid @ModelAttribute("companyForm") CompanyForm form,
			BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("companyId", id);
			return "admin/companies/form";
		}
		companyService.update(id, form.getName(), form.getAddress(), form.getContactEmail());
		redirectAttributes.addFlashAttribute("successMessage", "Entreprise modifiée avec succès.");
		return "redirect:/admin/companies";
	}

	@PostMapping("/{id}/delete")
	public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			companyService.delete(id);
			redirectAttributes.addFlashAttribute("successMessage", "Entreprise supprimée avec succès.");
		} catch (ResourceInUseException exception) {
			redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
		}
		return "redirect:/admin/companies";
	}
}
