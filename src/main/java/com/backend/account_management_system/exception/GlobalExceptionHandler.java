package com.backend.account_management_system.exception;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.backend.account_management_system.model.dto.ErrorResponseDto;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<ErrorResponseDto> handleDuplicateEmailException(RuntimeException exception){
        ErrorResponseDto response = new ErrorResponseDto(Instant.now(), HttpStatus.CONFLICT.value(), "Duplicate Email", exception.getMessage());
        return new ResponseEntity<ErrorResponseDto>(response, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(InvalidPasswordException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidPasswordException(RuntimeException exception){
        ErrorResponseDto response = new ErrorResponseDto(Instant.now(), HttpStatus.BAD_REQUEST.value(), "Invalid Password", exception.getMessage());
        return new ResponseEntity<ErrorResponseDto>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidRefreshTokenException(RuntimeException exception){
        ErrorResponseDto response = new ErrorResponseDto(Instant.now(), HttpStatus.UNAUTHORIZED.value(), "Invalid Refresh Token", exception.getMessage());
        return new ResponseEntity<ErrorResponseDto>(response, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(AppAccountNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleAppAccountNotFound(RuntimeException exception){
        ErrorResponseDto response = new ErrorResponseDto(Instant.now(), HttpStatus.NOT_FOUND.value(), "Not Found", exception.getMessage());
        return new ResponseEntity<ErrorResponseDto>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponseDto> handleAuthenticationException(AuthenticationException exception){
        ErrorResponseDto response = new ErrorResponseDto(Instant.now(), HttpStatus.UNAUTHORIZED.value(), "Unauthorized", "Email or password is incorrect");
        return new ResponseEntity<ErrorResponseDto>(response, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDto> handleUnreadableBodyException(HttpMessageNotReadableException exception){
        ErrorResponseDto response = new ErrorResponseDto(Instant.now(), HttpStatus.BAD_REQUEST.value(), "Bad Request", "Request body is missing or malformed");
        return new ResponseEntity<ErrorResponseDto>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> handleValidationException(MethodArgumentNotValidException exception) {
        Map<String, String> errors = new HashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(e -> errors.put(e.getField(), e.getDefaultMessage()));
        ErrorResponseDto response = new ErrorResponseDto(Instant.now(), HttpStatus.BAD_REQUEST.value(), "Validation Failed", errors);
        return new ResponseEntity<ErrorResponseDto>(response, HttpStatus.BAD_REQUEST);
    }

}
