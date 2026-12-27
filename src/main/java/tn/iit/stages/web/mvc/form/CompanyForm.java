package tn.iit.stages.web.mvc.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CompanyForm {

	@NotBlank
	@Size(max = 160)
	private String name = "";

	@Size(max = 255)
	private String address = "";

	@Email
	@Size(max = 255)
	private String contactEmail = "";

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getAddress() { return address; }
	public void setAddress(String address) { this.address = address; }
	public String getContactEmail() { return contactEmail; }
	public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
}
