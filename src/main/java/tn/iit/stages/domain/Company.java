package tn.iit.stages.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "companies")
public class Company {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank
	@Size(max = 160)
	@Column(nullable = false, length = 160)
	private String name;

	@Size(max = 255)
	@Column(length = 255)
	private String address;

	@Email
	@Size(max = 255)
	@Column(length = 255)
	private String contactEmail;

	protected Company() {
	}

	public Company(String name, String address, String contactEmail) {
		update(name, address, contactEmail);
	}

	public void update(String name, String address, String contactEmail) {
		this.name = name.trim();
		this.address = normalizeOptional(address);
		this.contactEmail = normalizeOptional(contactEmail);
	}

	private String normalizeOptional(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim();
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getAddress() {
		return address;
	}

	public String getContactEmail() {
		return contactEmail;
	}
}