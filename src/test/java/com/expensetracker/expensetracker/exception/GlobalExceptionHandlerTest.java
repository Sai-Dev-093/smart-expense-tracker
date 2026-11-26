
package com.expensetracker.expensetracker.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler =
            new GlobalExceptionHandler();

    // 1. Test invalid JSON exception
    @Test
    void testHandleInvalidJson() {

        HttpInputMessage inputMessage = mock(HttpInputMessage.class);

        HttpMessageNotReadableException exception =
                new HttpMessageNotReadableException(
                        "Invalid JSON",
                        inputMessage
                );

        ResponseEntity<Map<String, String>> response =
                handler.handleInvalidJson(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        assertNotNull(response.getBody());

        assertEquals(
                "Invalid request data. Please check the date format. Use yyyy-MM-dd.",
                response.getBody().get("message")
        );
    }

    // 2. Test unexpected generic exception
    @Test
    void testHandleGenericException() {

        // Create a sample exception
        Exception exception =
                new RuntimeException("Test exception");

        ResponseEntity<Map<String, String>> response =
                handler.handleGenericException(exception);

        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR,
                response.getStatusCode()
        );

        assertNotNull(response.getBody());

        assertEquals(
                "Something went wrong",
                response.getBody().get("message")
        );
    }
}
