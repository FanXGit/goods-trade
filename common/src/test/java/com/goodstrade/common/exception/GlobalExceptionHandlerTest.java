package com.goodstrade.common.exception;

import com.goodstrade.common.api.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleBusinessNotFound() {
        ResponseEntity<ApiResponse<Void>> response = handler.handleBusiness(new BusinessException(ErrorCode.NOT_FOUND));
        assertThat(response.getStatusCode().value()).isEqualTo(404);
    }

    @Test
    void handleBusinessBadRequest() {
        ResponseEntity<ApiResponse<Void>> response = handler.handleBusiness(new BusinessException(ErrorCode.BAD_REQUEST));
        assertThat(response.getStatusCode().value()).isEqualTo(400);
    }

    @Test
    void handleValidation() throws NoSuchMethodException {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "obj");
        bindingResult.addError(new FieldError("obj", "name", "must not be blank"));
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);
        ResponseEntity<ApiResponse<Void>> response = handler.handleValidation(ex);
        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody().getMessage()).contains("name");
    }

    @Test
    void handleGeneric() {
        ResponseEntity<ApiResponse<Void>> response = handler.handleGeneric(new RuntimeException("boom"));
        assertThat(response.getStatusCode().value()).isEqualTo(500);
    }
}
