package com.lucileudo.scheduling.exceptions;

import java.time.Instant;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private ResponseEntity<ApiError> build(int status, String error, String message, HttpServletRequest request) {

		ApiError body = new ApiError(Instant.now(), status, error, message, request.getRequestURI());
		return ResponseEntity.status(status).body(body);

	}

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiError> notFound(ResourceNotFoundException ex, HttpServletRequest req) {
		return build(404, "Not Found", ex.getMessage(), req);
	}

	@ExceptionHandler(ConflictException.class)
	public ResponseEntity<ApiError> conflict(ConflictException ex, HttpServletRequest req) {
		return build(409, "Conflict", ex.getMessage(), req);
	}

	@ExceptionHandler(BusinessException.class)
	public ResponseEntity<ApiError> business(BusinessException ex, HttpServletRequest req) {
		return build(422, "Unprocessable Entity", ex.getMessage(), req);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex, HttpServletRequest req) {
		String message = ex.getBindingResult().getFieldErrors().stream()
				.map(f -> f.getField() + ": " + f.getDefaultMessage()).collect(Collectors.joining("; "));
		return build(400, "Bad Request", message, req);

	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiError> unreadable(HttpMessageNotReadableException ex, HttpServletRequest req) {

		return build(400, "Bad Request", "Corpo da requisição inválido ou mal formatado", req);
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ApiError> forbidden(AccessDeniedException ex, HttpServletRequest req) {
		return build(403, "Forbidden", ex.getMessage(), req);
	}

	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<ApiError> unauthorized(AuthenticationException ex, HttpServletRequest req) {
		return build(401, "Unauthorized", ex.getMessage(), req);
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ApiError> integrity(DataIntegrityViolationException ex, HttpServletRequest req) {
		return build(409, "Conflict", "Conflito de dados: o registro viola uma restrição", req);
	}
}
