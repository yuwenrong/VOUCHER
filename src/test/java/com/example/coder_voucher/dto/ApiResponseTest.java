package com.example.coder_voucher.dto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

@DisplayName("ApiResponse DTO 测试")
class ApiResponseTest {

    private ApiResponse<String> apiResponse;

    @BeforeEach
    void setUp() {
        apiResponse = new ApiResponse<>();
    }

    @Test
    @DisplayName("测试默认构造函数")
    void testDefaultConstructor() {
        ApiResponse<String> response = new ApiResponse<>();
        assertNotNull(response.getTimestamp());
    }

    @Test
    @DisplayName("测试带参数的构造函数")
    void testParameterizedConstructor() {
        String data = "test data";
        String message = "success message";
        boolean success = true;

        ApiResponse<String> response = new ApiResponse<>(success, message, data);

        assertEquals(success, response.isSuccess());
        assertEquals(message, response.getMessage());
        assertEquals(data, response.getData());
        assertNotNull(response.getTimestamp());
    }

    @Test
    @DisplayName("测试 success 静态方法（带数据）")
    void testSuccessMethodWithData() {
        String testData = "test data";
        ApiResponse<String> response = ApiResponse.success(testData);

        assertTrue(response.isSuccess());
        assertEquals("Success", response.getMessage());
        assertEquals(testData, response.getData());
        assertNotNull(response.getTimestamp());
    }

    @Test
    @DisplayName("测试 success 静态方法（带消息和数据）")
    void testSuccessMethodWithMessageAndData() {
        String testData = "test data";
        String testMessage = "custom success message";
        ApiResponse<String> response = ApiResponse.success(testMessage, testData);

        assertTrue(response.isSuccess());
        assertEquals(testMessage, response.getMessage());
        assertEquals(testData, response.getData());
        assertNotNull(response.getTimestamp());
    }

    @Test
    @DisplayName("测试 error 静态方法")
    void testErrorMethod() {
        String errorMessage = "error message";
        ApiResponse<String> response = ApiResponse.error(errorMessage);

        assertFalse(response.isSuccess());
        assertEquals(errorMessage, response.getMessage());
        assertNull(response.getData());
        assertNotNull(response.getTimestamp());
    }

    @Test
    @DisplayName("测试 Getter 和 Setter 方法")
    void testGettersAndSetters() {
        boolean success = false;
        String message = "test message";
        String data = "test data";
        LocalDateTime timestamp = LocalDateTime.now();

        apiResponse.setSuccess(success);
        apiResponse.setMessage(message);
        apiResponse.setData(data);
        apiResponse.setTimestamp(timestamp);

        assertEquals(success, apiResponse.isSuccess());
        assertEquals(message, apiResponse.getMessage());
        assertEquals(data, apiResponse.getData());
        assertEquals(timestamp, apiResponse.getTimestamp());
    }

    @Test
    @DisplayName("测试 getTimestamp 方法")
    void testGetTimestamp() {
        LocalDateTime before = LocalDateTime.now();
        ApiResponse<String> response = new ApiResponse<>();
        LocalDateTime after = LocalDateTime.now();

        assertTrue(response.getTimestamp().isEqual(before) || response.getTimestamp().isAfter(before));
        assertTrue(response.getTimestamp().isEqual(after) || response.getTimestamp().isBefore(after));
    }

    @Test
    @DisplayName("测试泛型类型支持")
    void testGenericTypes() {
        // 测试不同泛型类型的响应
        ApiResponse<Integer> intResponse = ApiResponse.success(42);
        ApiResponse<Object> objResponse = ApiResponse.error("Error occurred");

        assertEquals(Integer.valueOf(42), intResponse.getData());
        assertFalse(objResponse.isSuccess());
        assertEquals("Error occurred", objResponse.getMessage());
    }
}