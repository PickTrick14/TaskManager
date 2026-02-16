package com.picktrick.lectureproject.exception;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;

@ControllerAdvice
public class ExceptionHandlers {
    private final Logger log = LoggerFactory.getLogger(ExceptionHandlers.class);

    @ExceptionHandler(exception = Exception.class)
    public ResponseEntity<ErrorResponseDto> GlobalExceptionHandler(Exception e) {
        log.error("Handle unknown error: ", e);

        ErrorResponseDto dto = new ErrorResponseDto(
                "Unknow error",
                e.getMessage(),
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.REQUEST_TIMEOUT).body(dto);
    }

    @ExceptionHandler(exception = {
            IllegalArgumentException.class,
            IllegalStateException.class,
            MethodArgumentNotValidException.class})
    public ResponseEntity<ErrorResponseDto> BadRequestHandler(Exception e) {
        log.error("Handle badRequest error: ", e);

        ErrorResponseDto dto = new ErrorResponseDto(
                "Bad request error",
                e.getMessage(),
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(dto);
    }

    @ExceptionHandler(exception = EntityNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> NotFoundHandler(Exception e) {
        log.error("Handle notFound error: ", e);

        ErrorResponseDto dto = new ErrorResponseDto(
                "Not found error",
                e.getMessage(),
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(dto);
    }
}
