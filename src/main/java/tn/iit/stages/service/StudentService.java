package tn.iit.stages.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.domain.Student;
import tn.iit.stages.repository.InternshipRepository;
import tn.iit.stages.repository.StudentRepository;
import tn.iit.stages.repository.TeacherRepository;
import tn.iit.stages.domain.Teacher;
import tn.iit.stages.domain.Internship;
import tn.iit.stages.service.exception.DuplicateResourceException;
import tn.iit.stages.service.exception.ResourceInUseException;
import tn.iit.stages.service.exception.ResourceNotFoundException;

@Service
@Transactional(readOnly = true)
public class StudentService {

	private final StudentRepository studentRepository;
	private final InternshipRepository internshipRepository;
	private final TeacherRepository teacherRepository;

	public StudentService(StudentRepository studentRepository, InternshipRepository internshipRepository,
			TeacherRepository teacherRepository) {
		this.studentRepository = studentRepository;
		this.internshipRepository = internshipRepository;
		this.teacherRepository = teacherRepository;
	}

	public List<Student> findAll() {
		return studentRepository.findAllByOrderByLastNameAscFirstNameAsc();
	}

	public Student findById(Long id) {
		return studentRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Student", id));
	}

	@Transactional
	public Student create(String studentNumber, String firstName, String lastName, String email) {
		if (studentRepository.existsByStudentNumberIgnoreCase(studentNumber)) {
			throw new DuplicateResourceException("Student number is already in use");
		}
		if (studentRepository.existsByEmailIgnoreCase(email)) {
			throw new DuplicateResourceException("Student email is already in use");
		}
		return studentRepository.save(new Student(studentNumber, firstName, lastName, email));
	}

	@Transactional
	public Student update(Long id, String studentNumber, String firstName, String lastName, String email) {
		Student student = findById(id);
		if (studentRepository.existsByStudentNumberIgnoreCaseAndIdNot(studentNumber, id)) {
			throw new DuplicateResourceException("Student number is already in use");
		}
		if (studentRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
			throw new DuplicateResourceException("Student email is already in use");
		}
		student.update(studentNumber, firstName, lastName, email);
		return student;
	}

	@Transactional
	public Student assignTeacher(Long studentId, Long teacherId) {
		Student student = findById(studentId);
		Teacher teacher = teacherRepository.findById(teacherId)
				.orElseThrow(() -> new ResourceNotFoundException("Teacher", teacherId));
		student.assignTeacher(teacher);
		for (Internship internship : internshipRepository.findAllByStudent_IdOrderByStartDateDesc(studentId)) {
			internship.assignTeacher(teacher);
		}
		return student;
	}

	@Transactional
	public void delete(Long id) {
		if (internshipRepository.existsByStudent_Id(id)) {
			throw new ResourceInUseException("Student has associated internships");
		}
		studentRepository.delete(findById(id));
	}
}