package com.otp.otpservice.exception;

import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Глобальный обработчик исключений. Перехватывает ошибки из контроллера и возвращает ответ */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
  /** Обработка ошибки валидации */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<?> handleValidationExceptions(MethodArgumentNotValidException error) {
    Map<String, String> errors = new HashMap<>();

    error
        .getBindingResult()
        .getAllErrors()
        .forEach(
            objectError -> {
              String fieldName = ((FieldError) objectError).getField();
              String errorMessage = objectError.getDefaultMessage();
              errors.put(fieldName, errorMessage);
            });

    log.warn("[ERROR] MethodArgumentNotValidException with errors={}", errors, error);
    return ResponseEntity.badRequest().body(errors);
  }

  /** Обработка ошибки аутентификации */
  @ExceptionHandler(BadCredentialsException.class)
  public ResponseEntity<?> handleBadCredentialsExceptions(BadCredentialsException error) {
    log.warn("[ERROR] Authentication failed: {}", error.getMessage(), error);
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .body("Invalid login or password: " + error.getMessage());
  }

  /** Обработка бизнес-ошибки из сервисов */
  @ExceptionHandler(RuntimeException.class)
  public ResponseEntity<?> handleRuntimeException(RuntimeException error) {
    log.error("[ERROR] RuntimeException: {}", error.getMessage(), error);
    return ResponseEntity.badRequest().body(error.getMessage());
  }

  /** Обработка ошибки формата запроса */
  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<?> handleHttpMessageNotReadableException(
      HttpMessageNotReadableException error) {
    log.error("[ERROR] Invalid request format: {}", error.getMessage(), error);
    return ResponseEntity.badRequest().body("Invalid request format: " + error.getMessage());
  }

  /** Обработка остальных ошибок */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<?> handleGenericException(Exception error) {
    log.error("[ERROR] Unexpected error: {}", error.getMessage(), error);
    return ResponseEntity.internalServerError()
        .body("Internal server error: " + error.getMessage());
  }
}
