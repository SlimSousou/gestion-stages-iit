package tn.iit.stages.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.domain.Company;
import tn.iit.stages.repository.CompanyRepository;
import tn.iit.stages.service.exception.ResourceNotFoundException;

@Service
@Transactional(readOnly = true)
public class CompanyService {

	private final CompanyRepository companyRepository;

	public CompanyService(CompanyRepository companyRepository) {
		this.companyRepository = companyRepository;
	}

	public List<Company> findAll() {
		return companyRepository.findAllByOrderByNameAsc();
	}

	public Company findById(Long id) {
		return companyRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Company", id));
	}

	@Transactional
	public Company create(String name, String address, String contactEmail) {
		return companyRepository.save(new Company(name, address, contactEmail));
	}

	@Transactional
	public Company update(Long id, String name, String address, String contactEmail) {
		Company company = findById(id);
		company.update(name, address, contactEmail);
		return company;
	}

	@Transactional
	public void delete(Long id) {
		companyRepository.delete(findById(id));
	}
}