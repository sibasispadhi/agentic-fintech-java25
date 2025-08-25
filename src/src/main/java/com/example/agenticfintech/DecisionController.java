package com.example.agenticfintech;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ControllerAdvice;

@RestController
@RequestMapping("/api")
public class DecisionController {
    private static final Logger logger = LoggerFactory.getLogger(DecisionController.class);
    private final DecisionService service;

    public DecisionController(DecisionService service) {
        this.service = service;
    }

    @PostMapping("/decision")
    public ResponseEntity<DecisionResponse> decide(@RequestBody RequestDto req) {
        var start = System.nanoTime();
        try {
            logger.info("Received decision request: {}", req);
            var result = service.decide(req);
            result.setLatencyMs((System.nanoTime() - start) / 1_000_000);
            logger.info("Decision response: {}", result);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("Error processing decision request", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new DecisionResponse("error", "Internal server error: " + e.getMessage()));
        }
    }
}

@ControllerAdvice
class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleValidationException(MethodArgumentNotValidException ex) {
        return ResponseEntity.badRequest().body("Validation error: " + ex.getMessage());
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGenericException(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + ex.getMessage());
    }
}
