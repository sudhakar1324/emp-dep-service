package com.empdep.config;

import com.empdep.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {
    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void handleNotFoundProduces404() {
        ResponseEntity<Object> resp = handler.handleNotFound(new ResourceNotFoundException("not here"));
        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
        assertTrue(((Map)resp.getBody()).containsKey("error"));
    }

    @Test
    void handleValidationProducesBadRequest() {
        // simulate a validation exception with one field error
        Object target = new Object();
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(target, "obj");
        bindingResult.addError(new FieldError("obj", "field", "bad"));
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);
        ResponseEntity<Object> resp = handler.handleMethodArgumentNotValid(ex);
        assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
        Map<?,?> body = (Map<?,?>)resp.getBody();
        assertTrue(body.containsKey("field"));
    }
}