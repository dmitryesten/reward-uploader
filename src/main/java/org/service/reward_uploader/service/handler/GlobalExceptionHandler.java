package org.service.reward_uploader.service.handler;

import org.service.reward_uploader.exception.FileException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FileException.class)
    public ResponseEntity<String> handleFile(FileException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }

}
