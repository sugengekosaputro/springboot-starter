package com.springboot.starter.shared.exception;

import java.util.List;

import jakarta.validation.ConstraintViolationException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.springboot.starter.shared.response.ApiError;
import com.springboot.starter.shared.response.ApiResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(ApiException.class)
	public ResponseEntity<ApiResponse<Void>> handleApiException(ApiException exception) {
		return ResponseEntity
				.status(exception.getStatus())
				.body(ApiResponse.error(exception.getMessage(), ApiError.of(exception.getCode(), exception.getMessage())));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException exception) {
		List<ApiError> errors = exception.getBindingResult()
				.getFieldErrors()
				.stream()
				.map(error -> ApiError.field(error.getField(), "VALIDATION_ERROR", error.getDefaultMessage()))
				.toList();
		return ResponseEntity
				.badRequest()
				.body(ApiResponse.error("Validation failed", errors));
	}

	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ApiResponse<Void>> handleConstraintViolation(ConstraintViolationException exception) {
		List<ApiError> errors = exception.getConstraintViolations()
				.stream()
				.map(violation -> ApiError.field(
						violation.getPropertyPath().toString(),
						"VALIDATION_ERROR",
						violation.getMessage()
				))
				.toList();
		return ResponseEntity
				.badRequest()
				.body(ApiResponse.error("Validation failed", errors));
	}

	@ExceptionHandler(BadCredentialsException.class)
	public ResponseEntity<ApiResponse<Void>> handleBadCredentials(BadCredentialsException exception) {
		return ResponseEntity
				.status(HttpStatus.UNAUTHORIZED)
				.body(ApiResponse.error("Invalid credentials", ApiError.of("INVALID_CREDENTIALS", "Invalid credentials")));
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException exception) {
		return ResponseEntity
				.status(HttpStatus.FORBIDDEN)
				.body(ApiResponse.error("Access denied", ApiError.of("ACCESS_DENIED", "Access denied")));
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ApiResponse<Void>> handleDataIntegrity(DataIntegrityViolationException exception) {
		return ResponseEntity
				.status(HttpStatus.CONFLICT)
				.body(ApiResponse.error("Data conflict", ApiError.of("DATA_CONFLICT", "Data conflict")));
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ApiResponse<Void>> handleIllegalArgument(IllegalArgumentException exception) {
		return ResponseEntity
				.badRequest()
				.body(ApiResponse.error(exception.getMessage(), ApiError.of("BAD_REQUEST", exception.getMessage())));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception exception) {
		return ResponseEntity
				.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(ApiResponse.error("Unexpected server error", ApiError.of("INTERNAL_ERROR", "Unexpected server error")));
	}

}
