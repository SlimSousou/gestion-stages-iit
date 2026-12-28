package tn.iit.stages.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Locale;

@Entity
@Table(name = "students")
public class Student {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank
	@Size(max = 32)
	@Column(nullable = false, unique = true, length = 32)
	private String studentNumber;

	@NotBlank
	@Size(max = 80)
	@Column(nullable = false, length = 80)
	private String firstName;

	@NotBlank
	@Size(max = 80)
	@Column(nullable = false, length = 80)
	private String lastName;

	@NotBlank
	@Email
	@Size(max = 255)
	@Column(nullable = false, unique = true, length = 255)
	private String email;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "assigned_teacher_id")
	private Teacher assignedTeacher;

	protected Student() {
	}

	public Student(String studentNumber, String firstName, String lastName, String email) {
		update(studentNumber, firstName, lastName, email);
	}

	public void assignTeacher(Teacher teacher) {
		this.assignedTeacher = teacher;
	}

	public void update(String studentNumber, String firstName, String lastName, String email) {
		this.studentNumber = studentNumber.trim().toUpperCase(Locale.ROOT);
		this.firstName = firstName.trim();
		this.lastName = lastName.trim();
		this.email = email.trim().toLowerCase(Locale.ROOT);
	}

	public Long getId() {
		return id;
	}

	public String getStudentNumber() {
		return studentNumber;
	}

	public String getFirstName() {
		return firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public String getEmail() {
		return email;
	}

	public Teacher getAssignedTeacher() {
		return assignedTeacher;
	}
}