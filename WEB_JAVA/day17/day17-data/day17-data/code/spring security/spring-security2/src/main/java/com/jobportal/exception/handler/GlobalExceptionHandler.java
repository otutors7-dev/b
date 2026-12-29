package com.jobportal.exception.handler;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.jobportal.custom.exceptions.AuthenticationException;
import com.jobportal.custom.exceptions.ResourceNotFoundException;
import com.jobportal.dtos.ApiResponse;

@RestControllerAdvice // declares a spring bean containing common exc handling advice for all rest
						// controllers
public class GlobalExceptionHandler {
	// exception handling method - @Valid based exception(validating request body)
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<?> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
		System.out.println("in handle - bad request");
		// 1. Get list field errors
		List<FieldError> fieldErrors = e.getFieldErrors();
		// 2. Convert list -> Map<Key-String: field name,Value-String- err mesg
//		Map<String, String> errorMap = fieldErrors.stream() // Stream<FieldError>
//				.collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage));
		Map<String, String> errorMap = new HashMap<>();
		fieldErrors.forEach(f -> errorMap.put(f.getField(), f.getDefaultMessage()));

		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorMap);
	}

	// handle AuthenticationException
	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<?> handleAuthenticationException(AuthenticationException e) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED) // SC 401
				.body(new ApiResponse("Failed", LocalDateTime.now(), e.getMessage()));
	}

	// handle ResourceNotFoundException
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<?> handleResourceNotFoundException(ResourceNotFoundException e) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND) // SC 404
				.body(new ApiResponse("Failed", LocalDateTime.now(), e.getMessage()));
	}

	// handle any remaining exceptions - catch all
	@ExceptionHandler(Exception.class)
	public ResponseEntity<?> handleException(Exception e) {
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR) // SC 500
				.body(new ApiResponse("Failed", LocalDateTime.now(), e.getMessage()));
	}

}
