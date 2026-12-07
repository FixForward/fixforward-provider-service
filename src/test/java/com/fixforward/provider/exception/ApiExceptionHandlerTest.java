package com.fixforward.provider.exception;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.bind.MissingServletRequestParameterException;

import java.util.Map;

class ApiExceptionHandlerTest {

    @Test
    void missingRequiredQueryParameterReturnsBadRequest() {
        ApiExceptionHandler handler = new ApiExceptionHandler();
        HttpServletRequest request = new MockHttpServletRequest(
                "GET", "/internal/v1/matching/providers");
        MissingServletRequestParameterException exception =
                new MissingServletRequestParameterException("productCategoryId", "UUID");

        ResponseEntity<Map<String, Object>> response =
                handler.handleMissingRequestParameter(exception, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).containsEntry("status", 400);
        assertThat(response.getBody())
                .containsEntry("message", "Missing required request parameter: productCategoryId");
        assertThat(response.getBody())
                .containsEntry("path", "/internal/v1/matching/providers");
        assertThat(response.getBody())
                .containsEntry("details", Map.of("parameter", "productCategoryId"));
    }
}
