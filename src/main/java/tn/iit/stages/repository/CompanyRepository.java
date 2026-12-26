package tn.iit.stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.domain.Company;

public interface CompanyRepository extends JpaRepository<Company, Long> {

	List<Company> findAllByOrderByNameAsc();
}