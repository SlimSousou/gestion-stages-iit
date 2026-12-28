package tn.iit.stages.dto;

import java.time.LocalDate;
import tn.iit.stages.domain.Internship;
import tn.iit.stages.domain.InternshipStatus;

public record InternshipResponse(Long id, String title, String academicYear, LocalDate startDate,
		LocalDate endDate, InternshipStatus status, Person student, CompanyInfo company, Person teacher) {

	public record Person(Long id, String firstName, String lastName, String email) {
	}

	public record CompanyInfo(Long id, String name, String address, String contactEmail) {
	}

	public static InternshipResponse from(Internship stage) {
		var s = stage.getStudent();
		var c = stage.getCompany();
		var t = s.getAssignedTeacher() != null ? s.getAssignedTeacher() : stage.getTeacher();
		return new InternshipResponse(stage.getId(), stage.getTitle(), stage.getAcademicYear(),
				stage.getStartDate(), stage.getEndDate(), stage.getStatus(),
				new Person(s.getId(), s.getFirstName(), s.getLastName(), s.getEmail()),
				new CompanyInfo(c.getId(), c.getName(), c.getAddress(), c.getContactEmail()),
				t == null ? null : new Person(t.getId(), t.getFirstName(), t.getLastName(), t.getEmail()));
	}
}
