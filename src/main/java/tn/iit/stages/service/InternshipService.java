package tn.iit.stages.service;

import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.domain.Company;
import tn.iit.stages.domain.Internship;
import tn.iit.stages.domain.InternshipStatus;
import tn.iit.stages.domain.Student;
import tn.iit.stages.domain.Teacher;
import tn.iit.stages.repository.CompanyRepository;
import tn.iit.stages.repository.InternshipRepository;
import tn.iit.stages.repository.StudentRepository;
import tn.iit.stages.repository.TeacherRepository;
import tn.iit.stages.service.dto.InternshipStatistics;
import tn.iit.stages.service.exception.BusinessRuleViolationException;
import tn.iit.stages.service.exception.DuplicateResourceException;
import tn.iit.stages.service.exception.ResourceNotFoundException;

@Service
@Transactional(readOnly = true)
public class InternshipService {

	private final InternshipRepository internshipRepository;
	private final StudentRepository studentRepository;
	private final TeacherRepository teacherRepository;
	private final CompanyRepository companyRepository;

	public InternshipService(InternshipRepository internshipRepository, StudentRepository studentRepository,
			TeacherRepository teacherRepository, CompanyRepository companyRepository) {
		this.internshipRepository = internshipRepository;
		this.studentRepository = studentRepository;
		this.teacherRepository = teacherRepository;
		this.companyRepository = companyRepository;
	}

	public List<Internship> findAll() {
		return internshipRepository.findAllByOrderByAcademicYearDescStartDateAsc();
	}

	public Internship findById(Long id) {
		return internshipRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Internship", id));
	}

	public List<Internship> findByStudent(Long studentId) {
		if (!studentRepository.existsById(studentId)) {
			throw new ResourceNotFoundException("Student", studentId);
		}
		return internshipRepository.findAllByStudent_IdOrderByStartDateDesc(studentId);
	}

	public List<Internship> findByTeacher(Long teacherId) {
		if (!teacherRepository.existsById(teacherId)) {
			throw new ResourceNotFoundException("Teacher", teacherId);
		}
		return internshipRepository.findAllByTeacher_IdOrderByStartDateDesc(teacherId);
	}

	public InternshipStatistics getStatistics() {
		long planned = internshipRepository.countByStatus(InternshipStatus.PLANNED);
		long inProgress = internshipRepository.countByStatus(InternshipStatus.IN_PROGRESS);
		long completed = internshipRepository.countByStatus(InternshipStatus.COMPLETED);
		long cancelled = internshipRepository.countByStatus(InternshipStatus.CANCELLED);
		return new InternshipStatistics(planned + inProgress + completed + cancelled, planned, inProgress,
				completed, cancelled, internshipRepository.countByTeacherIsNull());
	}

	@Transactional
	public Internship create(Long studentId, Long companyId, String title, String academicYear,
			LocalDate startDate, LocalDate endDate) {
		if (startDate.isAfter(endDate)) {
			throw new BusinessRuleViolationException("Internship start date must be on or before its end date");
		}
		if (internshipRepository.existsByStudent_IdAndAcademicYear(studentId, academicYear.trim())) {
			throw new DuplicateResourceException("Student already has an internship for this academic year");
		}
		Student student = studentRepository.findById(studentId)
				.orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
		Company company = companyRepository.findById(companyId)
				.orElseThrow(() -> new ResourceNotFoundException("Company", companyId));
		Internship internship = new Internship(title, academicYear, startDate, endDate, student, company);
		if (student.getAssignedTeacher() != null) {
			internship.assignTeacher(student.getAssignedTeacher());
		}
		return internshipRepository.save(internship);
	}

	@Transactional
	public Internship assignTeacher(Long internshipId, Long teacherId) {
		Internship internship = internshipRepository.findForUpdateById(internshipId)
				.orElseThrow(() -> new ResourceNotFoundException("Internship", internshipId));
		Teacher teacher = teacherRepository.findById(teacherId)
				.orElseThrow(() -> new ResourceNotFoundException("Teacher", teacherId));
		Student student = internship.getStudent();
		student.assignTeacher(teacher);
		for (Internship studentInternship : internshipRepository.findAllByStudent_IdOrderByStartDateDesc(student.getId())) {
			studentInternship.assignTeacher(teacher);
		}
		return internship;
	}

	@Transactional
	public Student assignTeacherToStudent(Long studentId, Long teacherId) {
		if (!studentRepository.existsById(studentId)) {
			throw new ResourceNotFoundException("Student", studentId);
		}
		List<Internship> internships = internshipRepository.findAllByStudent_IdOrderByStartDateDesc(studentId);
		Teacher teacher = teacherRepository.findById(teacherId)
				.orElseThrow(() -> new ResourceNotFoundException("Teacher", teacherId));
		Student student = studentRepository.findById(studentId)
				.orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
		student.assignTeacher(teacher);
		for (Internship internship : internships) {
			internship.assignTeacher(teacher);
		}
		return student;
	}
}