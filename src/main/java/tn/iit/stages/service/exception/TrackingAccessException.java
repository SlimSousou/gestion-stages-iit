package tn.iit.stages.service.exception;

public class TrackingAccessException extends RuntimeException {

	public TrackingAccessException() {
		super("Ce profil ne peut pas accéder à cette opération.");
	}
}
