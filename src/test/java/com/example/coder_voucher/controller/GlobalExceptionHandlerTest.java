package com.example.coder_voucher.controller;

import com.example.coder_voucher.dto.ApiResponse;
import com.example.coder_voucher.exception.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("GlobalExceptionHandler 测试")
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    @DisplayName("测试处理券未找到异常")
    void testHandleVoucherNotFoundException() {
        VoucherNotFoundException ex = new VoucherNotFoundException("Voucher not found with code: NONEXISTENT");

        ResponseEntity<ApiResponse<Void>> response = exceptionHandler.handleVoucherNotFoundException(ex);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals("Voucher not found with code: NONEXISTENT", response.getBody().getMessage());
    }

    @Test
    @DisplayName("测试处理用户未找到异常")
    void testHandleUserNotFoundException() {
        UserNotFoundException ex = UserNotFoundException.byUsername("nonexistent");

        ResponseEntity<ApiResponse<Void>> response = exceptionHandler.handleUserNotFoundException(ex);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals("User not found with username: nonexistent", response.getBody().getMessage());
    }

    @Test
    @DisplayName("测试处理券不可用异常")
    void testHandleVoucherNotAvailableException() {
        VoucherNotAvailableException ex = new VoucherNotAvailableException("Voucher is not available");

        ResponseEntity<ApiResponse<Void>> response = exceptionHandler.handleVoucherNotAvailableException(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals("Voucher is not available", response.getBody().getMessage());
    }

    @Test
    @DisplayName("测试处理券已领取异常")
    void testHandleVoucherAlreadyClaimedException() {
        VoucherAlreadyClaimedException ex = new VoucherAlreadyClaimedException("Voucher already claimed");

        ResponseEntity<ApiResponse<Void>> response = exceptionHandler.handleVoucherAlreadyClaimedException(ex);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals("Voucher already claimed", response.getBody().getMessage());
    }

    @Test
    @DisplayName("测试处理券不能回滚异常")
    void testHandleVoucherCannotBeRollbackException() {
        VoucherCannotBeRollbackException ex = new VoucherCannotBeRollbackException("Voucher cannot be rolled back");

        ResponseEntity<ApiResponse<Void>> response = exceptionHandler.handleVoucherCannotBeRollbackException(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals("Voucher cannot be rolled back", response.getBody().getMessage());
    }

    @Test
    @DisplayName("测试处理非法参数异常")
    void testHandleIllegalArgumentException() {
        IllegalArgumentException ex = new IllegalArgumentException("Invalid argument provided");

        ResponseEntity<ApiResponse<Void>> response = exceptionHandler.handleIllegalArgumentException(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals("Invalid argument provided", response.getBody().getMessage());
    }

    @Test
    @DisplayName("测试处理验证异常")
    void testHandleValidationExceptions() {
        // 创建模拟的 BindingResult
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError1 = new FieldError("TestObject", "username", "Username is required");
        FieldError fieldError2 = new FieldError("TestObject", "email", "Email must be valid");
        
        when(bindingResult.getAllErrors()).thenReturn(Arrays.asList(fieldError1, fieldError2));
        
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<ApiResponse<Map<String, String>>> response = exceptionHandler.handleValidationExceptions(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals("Validation failed", response.getBody().getMessage());
        
        Map<String, String> errors = response.getBody().getData();
        assertEquals("Username is required", errors.get("username"));
        assertEquals("Email must be valid", errors.get("email"));
    }

    @Test
    @DisplayName("测试处理通用异常")
    void testHandleGenericException() {
        Exception ex = new Exception("Unexpected error occurred");

        ResponseEntity<ApiResponse<Void>> response = exceptionHandler.handleGenericException(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertTrue(response.getBody().getMessage().startsWith("An unexpected error occurred: "));
    }

    @Test
    @DisplayName("验证异常处理器注解")
    void testExceptionHandlerAnnotations() {
        // 验证类级别注解
        assertEquals(true, exceptionHandler.getClass().isAnnotationPresent(org.springframework.web.bind.annotation.RestControllerAdvice.class));
        
        // 验证方法级别的异常处理注解
        java.lang.reflect.Method[] methods = GlobalExceptionHandler.class.getDeclaredMethods();
        boolean hasVoucherNotFoundHandler = false;
        boolean hasUserNotFoundHandler = false;
        boolean hasGenericExceptionHandler = false;
        
        for (java.lang.reflect.Method method : methods) {
            if (method.isAnnotationPresent(org.springframework.web.bind.annotation.ExceptionHandler.class)) {
                org.springframework.web.bind.annotation.ExceptionHandler annotation = 
                    method.getAnnotation(org.springframework.web.bind.annotation.ExceptionHandler.class);
                
                for (Class<?> exceptionType : annotation.value()) {
                    if (exceptionType == VoucherNotFoundException.class) {
                        hasVoucherNotFoundHandler = true;
                    }
                    if (exceptionType == UserNotFoundException.class) {
                        hasUserNotFoundHandler = true;
                    }
                    if (exceptionType == Exception.class) {
                        hasGenericExceptionHandler = true;
                    }
                }
            }
        }
        
        assertTrue(hasVoucherNotFoundHandler);
        assertTrue(hasUserNotFoundHandler);
        assertTrue(hasGenericExceptionHandler);
    }
}