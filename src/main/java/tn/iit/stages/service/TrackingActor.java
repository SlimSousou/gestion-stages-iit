package tn.iit.stages.service;

import tn.iit.stages.domain.Internship;
import tn.iit.stages.service.exception.TrackingAccessException;

public record TrackingActor(Role role, Long id) {

	public enum Role {
		STUDENT, TEACHER
	}

	public void require(Role expected, Long owner) {
		if (expected != role || owner == null || !owner.equals(id)) {
			throw new TrackingAccessException();
		}
	}

	public void check(Internship stage) {
		if (role == Role.STUDENT) {
			require(Role.STUDENT, stage.getStudent().getId());
		} else {
			var assigned = stage.getStudent().getAssignedTeacher();
			var teacher = assigned != null ? assigned : stage.getTeacher();
			require(Role.TEACHER, teacher == null ? null : teacher.getId());
		}
	}
}
