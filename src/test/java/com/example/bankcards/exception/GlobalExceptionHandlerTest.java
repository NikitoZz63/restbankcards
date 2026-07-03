package com.example.bankcards.exception;

import com.example.bankcards.dto.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handlesBadRequestWithJsonBody() {
        ResponseEntity<ErrorResponse> response = handler.handleBadRequest(new BadRequestException("Wrong request"));
        ErrorResponse body = response.getBody();

        assertEquals(400, response.getStatusCode().value());
        assertNotNull(body);
        assertEquals(400, body.status());
        assertEquals("Wrong request", body.message());
    }

    @Test
    void handlesUnexpectedErrorWithJsonBody() {
        ResponseEntity<ErrorResponse> response = handler.handleUnexpected();
        ErrorResponse body = response.getBody();

        assertEquals(500, response.getStatusCode().value());
        assertNotNull(body);
        assertEquals(500, body.status());
        assertEquals("Internal server error", body.message());
    }
}
