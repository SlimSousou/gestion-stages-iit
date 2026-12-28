package tn.iit.stages.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.domain.Teacher;
import tn.iit.stages.repository.InternshipRepository;
import tn.iit.stages.repository.TeacherRepository;
import tn.iit.stages.repository.StudentRepository;
import tn.iit.stages.service.exception.DuplicateResourceException;
import tn.iit.stages.service.exception.ResourceInUseException;
import tn.iit.stages.service.exception.ResourceNotFoundException;

@Service
@Transactional(readOnly = true)
public class TeacherService {

	private final TeacherRepository teacherRepository;
	private final InternshipRepository internshipRepository;
	private final StudentRepository studentRepository;

	public TeacherService(TeacherRepository teacherRepository, InternshipRepository internshipRepository,
			StudentRepository studentRepository) {
		this.teacherRepository = teacherRepository;
		this.internshipRepository = internshipRepository;
		this.studentRepository = studentRepository;
	}

	public List<Teacher> findAll() {
		return teacherRepository.findAllByOrderByLastNameAscFirstNameAsc();
	}

	public Teacher findById(Long id) {
		return teacherRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Teacher", id));
	}

	@Transactional
	public Teacher create(String firstName, String lastName, String email) {
		if (teacherRepository.existsByEmailIgnoreCase(email)) {
			throw new DuplicateResourceException("Teacher email is already in use");
		}
		return teacherRepository.save(new Teacher(firstName, lastName, email));
	}

	@Transactional
	public Teacher update(Long id, String firstName, String lastName, String email) {
		Teacher teacher = findById(id);
		if (teacherRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
			throw new DuplicateResourceException("Teacher email is already in use");
		}
		teacher.update(firstName, lastName, email);
		return teacher;
	}

	@Transactional
	public void delete(Long id) {
		if (internshipRepository.existsByTeacher_Id(id) || studentRepository.existsByAssignedTeacher_Id(id)) {
			throw new ResourceInUseException("Teacher is supervising internships");
		}
		teacherRepository.delete(findById(id));
	}
}