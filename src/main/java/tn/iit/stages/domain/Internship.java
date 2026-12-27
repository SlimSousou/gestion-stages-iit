package tn.iit.stages.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;
import tn.iit.stages.service.exception.BusinessRuleViolationException;

@Entity
@Table(name = "internships", uniqueConstraints = {
		@UniqueConstraint(name = "uk_internship_student_year", columnNames = { "student_id", "academic_year" })
})
public class Internship {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank
	@Size(max = 160)
	@Column(nullable = false, length = 160)
	private String title;

	@NotBlank
	@Size(max = 9)
	@Column(name = "academic_year", nullable = false, length = 9)
	private String academicYear;

	@NotNull
	@Column(name = "start_date", nullable = false)
	private LocalDate startDate;

	@NotNull
	@Column(name = "end_date", nullable = false)
	private LocalDate endDate;

	@NotNull
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private InternshipStatus status = InternshipStatus.PLANNED;

	@NotNull
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "student_id", nullable = false)
	private Student student;

	@NotNull
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "company_id", nullable = false)
	private Company company;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "teacher_id")
	private Teacher teacher;

	@OneToMany(mappedBy = "internship", cascade = CascadeType.PERSIST)
	private List<Milestone> milestones = new ArrayList<>();

	protected Internship() {
	}

	public Internship(String title, String academicYear, LocalDate startDate, LocalDate endDate,
			Student student, Company company) {
		this.title = title.trim();
		this.academicYear = academicYear.trim();
		this.startDate = startDate;
		this.endDate = endDate;
		this.student = student;
		this.company = company;
		initializeMilestones();
	}

	public void initializeMilestones() {
		if (milestones.isEmpty()) {
			milestones.add(new Milestone(this, "Cadrage", 1, startDate));
			milestones.add(new Milestone(this, "Rapport final", 2, endDate));
		}
	}

	public void transitionTo(InternshipStatus next) {
		boolean allowed = switch (status) {
			case PLANNED -> next == InternshipStatus.IN_PROGRESS || next == InternshipStatus.CANCELLED;
			case IN_PROGRESS -> next == InternshipStatus.CANCELLED ||
					(next == InternshipStatus.COMPLETED && !milestones.isEmpty()
							&& milestones.stream().allMatch(m -> m.getStatus() == MilestoneStatus.APPROVED));
			default -> false;
		};
		if (!allowed) {
			throw new BusinessRuleViolationException("Transition impossible. Vérifiez le statut et les étapes.");
		}
		status = next;
	}

	public void assignTeacher(Teacher teacher) {
		this.teacher = teacher;
	}

	public Long getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public String getAcademicYear() {
		return academicYear;
	}

	public LocalDate getStartDate() {
		return startDate;
	}

	public LocalDate getEndDate() {
		return endDate;
	}

	public InternshipStatus getStatus() {
		return status;
	}

	public Student getStudent() {
		return student;
	}

	public Company getCompany() {
		return company;
	}

	public Teacher getTeacher() {
		return teacher;
	}
}