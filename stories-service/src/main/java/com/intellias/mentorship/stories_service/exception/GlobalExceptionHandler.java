package com.intellias.mentorship.stories_service.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<String> handle(ResponseStatusException ex) {
    if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
      log.warn("404 Not Found: {}", ex.getReason());
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body(ex.getReason());
    }
    log.error("Unexpected error", ex);
    return ResponseEntity.status(ex.getStatusCode())
        .body(ex.getReason());
  }
}
