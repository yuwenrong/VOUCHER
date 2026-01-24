package com.example.coder_voucher.dto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ClaimVoucherRequest DTO 测试")
class ClaimVoucherRequestTest {

    private ClaimVoucherRequest request;

    @BeforeEach
    void setUp() {
        request = new ClaimVoucherRequest();
    }

    @Test
    @DisplayName("测试默认构造函数")
    void testDefaultConstructor() {
        ClaimVoucherRequest newRequest = new ClaimVoucherRequest();
        assertNotNull(newRequest);
    }

    @Test
    @DisplayName("测试带参数的构造函数")
    void testParameterizedConstructor() {
        String username = "testuser";
        String voucherCode = "VOUCHER123";

        ClaimVoucherRequest newRequest = new ClaimVoucherRequest(username, voucherCode);

        assertEquals(username, newRequest.getUsername());
        assertEquals(voucherCode, newRequest.getVoucherCode());
    }

    @Test
    @DisplayName("测试 Getter 和 Setter 方法")
    void testGettersAndSetters() {
        String username = "testuser";
        String voucherCode = "VOUCHER123";

        request.setUsername(username);
        request.setVoucherCode(voucherCode);

        assertEquals(username, request.getUsername());
        assertEquals(voucherCode, request.getVoucherCode());
    }

    @Test
    @DisplayName("测试空值情况")
    void testNullValues() {
        ClaimVoucherRequest newRequest = new ClaimVoucherRequest();
        
        assertNull(newRequest.getUsername());
        assertNull(newRequest.getVoucherCode());
    }

    @Test
    @DisplayName("测试边界值")
    void testBoundaryValues() {
        // 测试各种长度的用户名和券码
        String shortUsername = "a";
        String longUsername = "a".repeat(100);
        String shortVoucherCode = "A";
        String longVoucherCode = "A".repeat(100);

        request.setUsername(shortUsername);
        request.setVoucherCode(longVoucherCode);

        assertEquals(shortUsername, request.getUsername());
        assertEquals(longVoucherCode, request.getVoucherCode());

        request.setUsername(longUsername);
        request.setVoucherCode(shortVoucherCode);

        assertEquals(longUsername, request.getUsername());
        assertEquals(shortVoucherCode, request.getVoucherCode());
    }

    @Test
    @DisplayName("测试特殊字符")
    void testSpecialCharacters() {
        String usernameWithSpecialChars = "user_123@test.com";
        String voucherCodeWithSpecialChars = "VOUCHER-ABC_123";

        request.setUsername(usernameWithSpecialChars);
        request.setVoucherCode(voucherCodeWithSpecialChars);

        assertEquals(usernameWithSpecialChars, request.getUsername());
        assertEquals(voucherCodeWithSpecialChars, request.getVoucherCode());
    }
}