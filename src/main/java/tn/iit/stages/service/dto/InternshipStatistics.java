package tn.iit.stages.service.dto;

public record InternshipStatistics(
		long total,
		long planned,
		long inProgress,
		long completed,
		long cancelled,
		long withoutSupervisor) {
}