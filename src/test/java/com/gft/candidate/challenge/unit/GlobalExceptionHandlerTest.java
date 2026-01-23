package com.gft.candidate.challenge.unit;

import com.gft.candidate.challenge.infrastructure.in.rest.dto.ErrorResponse;
import com.gft.candidate.challenge.infrastructure.in.rest.controller.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private WebRequest mockRequest;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        mockRequest = new WebRequest() {
            @Override
            public String getHeader(String headerName) { return null; }
            @Override
            public String[] getHeaderValues(String headerName) { return new String[0]; }
            @Override
            public java.util.Iterator<String> getHeaderNames() { return java.util.Collections.emptyIterator(); }
            @Override
            public String getParameter(String paramName) { return null; }
            @Override
            public String[] getParameterValues(String paramName) { return new String[0]; }
            @Override
            public java.util.Iterator<String> getParameterNames() { return java.util.Collections.emptyIterator(); }
            @Override
            public java.util.Map<String, String[]> getParameterMap() { return java.util.Collections.emptyMap(); }
            @Override
            public java.util.Locale getLocale() { return java.util.Locale.getDefault(); }
            @Override
            public String getContextPath() { return ""; }
            @Override
            public String getRemoteUser() { return null; }
            @Override
            public java.security.Principal getUserPrincipal() { return null; }
            @Override
            public boolean isUserInRole(String role) { return false; }
            @Override
            public boolean isSecure() { return false; }
            @Override
            public boolean checkNotModified(long lastModifiedTimestamp) { return false; }
            @Override
            public boolean checkNotModified(String etag) { return false; }
            @Override
            public boolean checkNotModified(String etag, long lastModifiedTimestamp) { return false; }
            @Override
            public String getDescription(boolean includeClientInfo) { return "uri=/prices"; }
            @Override
            public Object getAttribute(String name, int scope) { return null; }
            @Override
            public void setAttribute(String name, Object value, int scope) {}
            @Override
            public void removeAttribute(String name, int scope) {}
            @Override
            public String[] getAttributeNames(int scope) { return new String[0]; }
            @Override
            public void registerDestructionCallback(String name, Runnable callback, int scope) {}
            @Override
            public Object resolveReference(String key) { return null; }
            @Override
            public String getSessionId() { return null; }
            @Override
            public Object getSessionMutex() { return null; }
        };
    }

    @Test
    @DisplayName("Handler returns BAD_REQUEST for MethodArgumentTypeMismatchException")
    void handleTypeMismatchReturnsBadRequest() {
        MethodArgumentTypeMismatchException ex = new MethodArgumentTypeMismatchException(
            "invalid",
            Long.class,
            "brandId",
            null,
            null
        );

        ResponseEntity<ErrorResponse> response = handler.handleTypeMismatch(ex, mockRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().message().contains("brandId"));
        assertEquals(400, response.getBody().status());
    }

    @Test
    @DisplayName("Handler returns INTERNAL_SERVER_ERROR for generic exceptions")
    void handleGenericExceptionReturnsInternalError() {
        Exception ex = new RuntimeException("Unexpected error");

        ResponseEntity<ErrorResponse> response = handler.handleGenericException(ex, mockRequest);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Internal server error", response.getBody().message());
        assertEquals(500, response.getBody().status());
    }
}

