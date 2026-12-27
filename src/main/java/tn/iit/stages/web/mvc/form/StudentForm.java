package tn.iit.stages.web.mvc.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class StudentForm {

	@NotBlank
	@Size(max = 32)
	private String studentNumber = "";

	@NotBlank
	@Size(max = 80)
	private String firstName = "";

	@NotBlank
	@Size(max = 80)
	private String lastName = "";

	@NotBlank
	@Email
	@Size(max = 255)
	private String email = "";

	public String getStudentNumber() { return studentNumber; }
	public void setStudentNumber(String studentNumber) { this.studentNumber = studentNumber; }
	public String getFirstName() { return firstName; }
	public void setFirstName(String firstName) { this.firstName = firstName; }
	public String getLastName() { return lastName; }
	public void setLastName(String lastName) { this.lastName = lastName; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
}
