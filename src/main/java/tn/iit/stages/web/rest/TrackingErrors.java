package tn.iit.stages.web.rest;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tn.iit.stages.service.exception.*;

@RestControllerAdvice(assignableTypes = TrackingController.class)
public class TrackingErrors {

	@ExceptionHandler(ResourceNotFoundException.class)
	ProblemDetail missing(ResourceNotFoundException error) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, error.getMessage());
	}

	@ExceptionHandler(TrackingAccessException.class)
	ProblemDetail forbidden(TrackingAccessException error) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, error.getMessage());
	}

	@ExceptionHandler(BusinessRuleViolationException.class)
	ProblemDetail conflict(BusinessRuleViolationException error) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, error.getMessage());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	ProblemDetail fields(MethodArgumentNotValidException error) {
		var field = error.getBindingResult().getFieldError();
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
				field == null ? "Données invalides." : field.getField() + " " + field.getDefaultMessage());
	}

	@ExceptionHandler({ ConstraintViolationException.class, HttpMessageNotReadableException.class,
			MissingRequestHeaderException.class, MethodArgumentTypeMismatchException.class, IllegalArgumentException.class })
	ProblemDetail invalid(Exception error) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, error instanceof IllegalArgumentException
				? "Lien HTTP ou HTTPS invalide." : "Vérifiez le profil, les identifiants et le format JSON.");
	}
}
