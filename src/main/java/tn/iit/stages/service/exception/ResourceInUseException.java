package tn.iit.stages.service.exception;

public class ResourceInUseException extends RuntimeException {

	public ResourceInUseException(String message) {
		super(message);
	}
}