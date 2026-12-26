package tn.iit.stages.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.domain.Student;
import tn.iit.stages.repository.StudentRepository;
import tn.iit.stages.service.exception.DuplicateResourceException;
import tn.iit.stages.service.exception.ResourceNotFoundException;

@Service
@Transactional(readOnly = true)
public class StudentService {

	private final StudentRepository studentRepository;

	public StudentService(StudentRepository studentRepository) {
		this.studentRepository = studentRepository;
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
	public void delete(Long id) {
		studentRepository.delete(findById(id));
	}
}