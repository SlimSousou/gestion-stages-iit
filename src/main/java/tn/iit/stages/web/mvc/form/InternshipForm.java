package tn.iit.stages.web.mvc.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class InternshipForm {

	@NotNull
	private Long studentId;

	@NotNull
	private Long companyId;

	private Long teacherId;

	@NotBlank
	@Size(max = 160)
	private String title = "";

	@NotBlank
	@Pattern(regexp = "\\d{4}-\\d{4}")
	private String academicYear = "";

	@NotNull
	private LocalDate startDate;

	@NotNull
	private LocalDate endDate;

	public Long getStudentId() { return studentId; }
	public void setStudentId(Long studentId) { this.studentId = studentId; }
	public Long getCompanyId() { return companyId; }
	public void setCompanyId(Long companyId) { this.companyId = companyId; }
	public Long getTeacherId() { return teacherId; }
	public void setTeacherId(Long teacherId) { this.teacherId = teacherId; }
	public String getTitle() { return title; }
	public void setTitle(String title) { this.title = title; }
	public String getAcademicYear() { return academicYear; }
	public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
	public LocalDate getStartDate() { return startDate; }
	public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
	public LocalDate getEndDate() { return endDate; }
	public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
}
