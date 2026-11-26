package com.careerHub.exception;



import java.time.Instant;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.careerHub.dto.ErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

	 @ExceptionHandler(RegistrationRoleNotAllowedException.class)
	 public ResponseEntity<ErrorResponse> handleRegistrationRoleNotAllowed(
			 RegistrationRoleNotAllowedException ex)
	 {
		 return error(HttpStatus.BAD_REQUEST, ex.getMessage());
	 }

	 @ExceptionHandler(UserAlreadyExistsException.class)
	 public ResponseEntity<ErrorResponse> handleUserAlreadyExists(UserAlreadyExistsException ex)
	 {
		 return error(HttpStatus.CONFLICT, ex.getMessage());
	 }

	 @ExceptionHandler(BadCredentialsException.class)
	 public ResponseEntity<ErrorResponse> handleBadCredentials(BadCredentialsException ex)
	 {
		 return error(HttpStatus.UNAUTHORIZED, ex.getMessage());
	 }


	 @ExceptionHandler(JobNotFoundException.class)
	 public ResponseEntity<ErrorResponse> handleJobNotFound(JobNotFoundException ex)
	 {
		 ErrorResponse errorResponse = new ErrorResponse();
		 
		 errorResponse.setStatus(404);
		 errorResponse.setMessage(ex.getMessage());
		 errorResponse.setTimestamp(Instant.now());
		 
		 return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
	 }
	
	 @ExceptionHandler(CompanyHasJobsException.class)
	 public ResponseEntity<String>handleCompanyHasJobs(CompanyHasJobsException ex)
	 {
		 return ResponseEntity
				 .status(HttpStatus.CONFLICT)
				 .body(ex.getMessage());
	 }
	 
	 @ExceptionHandler(ApplicationAlreadyExistsException.class)
	 public ResponseEntity<String> handleApplicationAlreadyExists(
	         ApplicationAlreadyExistsException ex) {

	     return ResponseEntity
	             .status(HttpStatus.CONFLICT)
	             .body(ex.getMessage());
	 }
	 
	 @ExceptionHandler(CompanyNotOwnedException.class)
	 
		 public ResponseEntity<String>handleCompanyNotOwned(CompanyNotOwnedException ex)
		 {
			 return ResponseEntity
					 .status(HttpStatus.FORBIDDEN)
					 .body(ex.getMessage());
					 
		 }
	 
	 @ExceptionHandler(MethodArgumentNotValidException.class)
	 public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex)
	 {
		 ErrorResponse errorResponse = new ErrorResponse();
		 
		 errorResponse.setStatus(400);
		 errorResponse.setMessage("Validation failed");
		 errorResponse.setTimestamp(Instant.now());
		 
		 return ResponseEntity
				 .status(HttpStatus.BAD_REQUEST)
				 .body(errorResponse);
		 
	 }
	 
	 @ExceptionHandler(CompanyNotFoundException.class)
	 public ResponseEntity<ErrorResponse> handleCompanyNotFound(CompanyNotFoundException ex)
	 {
		 ErrorResponse errorResponse = new ErrorResponse();
		 errorResponse.setStatus(404);
		 errorResponse.setMessage(ex.getMessage());
		 errorResponse.setTimestamp(Instant.now());
		 
		 return ResponseEntity
				 .status(HttpStatus.NOT_FOUND)
				 .body(errorResponse);
	 }
	 
	 @ExceptionHandler(ApplicationNotFoundException.class)
	 
	 public ResponseEntity<ErrorResponse> handleApplicationNotFound(ApplicationNotFoundException ex)
	 {
		ErrorResponse errorResponse = new ErrorResponse();
		
		errorResponse.setStatus(404);
		errorResponse.setMessage(ex.getMessage());
		errorResponse.setTimestamp(Instant.now());
	
		 return ResponseEntity
				 .status(HttpStatus.NOT_FOUND)
				 .body(errorResponse);
	 }
	 
	 
	 @ExceptionHandler(JobHasApplicationsException.class)
	 public ResponseEntity<ErrorResponse> handleJobHasApplications(
	         JobHasApplicationsException ex) {

	     ErrorResponse errorResponse = new ErrorResponse();
	     errorResponse.setStatus(409);
	     errorResponse.setMessage(ex.getMessage());
	     errorResponse.setTimestamp(Instant.now());

	     return ResponseEntity
	             .status(HttpStatus.CONFLICT)
	             .body(errorResponse);
	 }

	 private ResponseEntity<ErrorResponse> error(HttpStatus status, String message)
	 {
		 ErrorResponse errorResponse = new ErrorResponse();
		 errorResponse.setStatus(status.value());
		 errorResponse.setMessage(message);
		 errorResponse.setTimestamp(Instant.now());
		 return ResponseEntity.status(status).body(errorResponse);
	 }
	 
}
