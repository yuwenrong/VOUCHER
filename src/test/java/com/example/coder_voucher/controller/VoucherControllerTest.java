package com.example.coder_voucher.controller;

import com.example.coder_voucher.dto.ApiResponse;
import com.example.coder_voucher.dto.ClaimVoucherRequest;
import com.example.coder_voucher.entity.User;
import com.example.coder_voucher.entity.UserVoucher;
import com.example.coder_voucher.entity.Voucher;
import com.example.coder_voucher.service.VoucherService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@DisplayName("VoucherController 测试")
class VoucherControllerTest {

    @Mock
    private VoucherService voucherService;

    @InjectMocks
    private VoucherController voucherController;

    private Voucher voucher;
    private UserVoucher userVoucher;
    private User user;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        user = new User("testuser", "test@example.com", "Test User");
        user.setId(1L);
        voucher = new Voucher("VOUCHER123", "Test Voucher", "Description",
                              BigDecimal.TEN, "FIXED", BigDecimal.ZERO, 100,
                              LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1));
        voucher.setId(1L);
        userVoucher = new UserVoucher(user, voucher);
    }

    @Test
    @DisplayName("测试获取所有可用券")
    void testGetAvailableVouchers() {
        List<Voucher> vouchers = Arrays.asList(voucher);
        when(voucherService.getAvailableVouchers()).thenReturn(vouchers);

        ResponseEntity<ApiResponse<List<Voucher>>> response = voucherController.getAvailableVouchers();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Available vouchers retrieved successfully", response.getBody().getMessage());
        assertEquals(vouchers, response.getBody().getData());
        verify(voucherService).getAvailableVouchers();
    }

    @Test
    @DisplayName("测试获取所有券")
    void testGetAllVouchers() {
        List<Voucher> vouchers = Arrays.asList(voucher);
        when(voucherService.getAllVouchers()).thenReturn(vouchers);

        ResponseEntity<ApiResponse<List<Voucher>>> response = voucherController.getAllVouchers();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("All vouchers retrieved successfully", response.getBody().getMessage());
        assertEquals(vouchers, response.getBody().getData());
        verify(voucherService).getAllVouchers();
    }

    @Test
    @DisplayName("测试按券码获取券")
    void testGetVoucherByCode() {
        when(voucherService.getVoucherByCode("VOUCHER123")).thenReturn(voucher);

        ResponseEntity<ApiResponse<Voucher>> response = voucherController.getVoucherByCode("VOUCHER123");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Voucher retrieved successfully", response.getBody().getMessage());
        assertEquals(voucher, response.getBody().getData());
        verify(voucherService).getVoucherByCode("VOUCHER123");
    }

    @Test
    @DisplayName("测试领取券 - 成功")
    void testClaimVoucher_Success() {
        ClaimVoucherRequest request = new ClaimVoucherRequest("testuser", "VOUCHER123");
        when(voucherService.claimVoucher("testuser", "VOUCHER123")).thenReturn(userVoucher);

        ResponseEntity<ApiResponse<UserVoucher>> response = voucherController.claimVoucher(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Voucher claimed successfully", response.getBody().getMessage());
        assertEquals(userVoucher, response.getBody().getData());
        verify(voucherService).claimVoucher("testuser", "VOUCHER123");
    }

    @Test
    @DisplayName("测试回滚券 - 成功")
    void testRollbackVoucher_Success() {
        ClaimVoucherRequest request = new ClaimVoucherRequest("testuser", "VOUCHER123");
        when(voucherService.rollbackVoucher("testuser", "VOUCHER123")).thenReturn(userVoucher);

        ResponseEntity<ApiResponse<UserVoucher>> response = voucherController.rollbackVoucher(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Voucher rolled back successfully", response.getBody().getMessage());
        assertEquals(userVoucher, response.getBody().getData());
        verify(voucherService).rollbackVoucher("testuser", "VOUCHER123");
    }

    @Test
    @DisplayName("测试获取用户券列表")
    void testGetUserVouchers() {
        List<UserVoucher> userVouchers = Arrays.asList(userVoucher);
        when(voucherService.getUserVouchers("testuser")).thenReturn(userVouchers);

        ResponseEntity<ApiResponse<List<UserVoucher>>> response = voucherController.getUserVouchers("testuser");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("User vouchers retrieved successfully", response.getBody().getMessage());
        assertEquals(userVouchers, response.getBody().getData());
        verify(voucherService).getUserVouchers("testuser");
    }

    @Test
    @DisplayName("测试获取可回滚券列表")
    void testGetRollbackableVouchers() {
        List<UserVoucher> rollbackableVouchers = Arrays.asList(userVoucher);
        when(voucherService.getRollbackableVouchers("testuser")).thenReturn(rollbackableVouchers);

        ResponseEntity<ApiResponse<List<UserVoucher>>> response = voucherController.getRollbackableVouchers("testuser");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Rollbackable vouchers retrieved successfully", response.getBody().getMessage());
        assertEquals(rollbackableVouchers, response.getBody().getData());
        verify(voucherService).getRollbackableVouchers("testuser");
    }

    @Test
    @DisplayName("测试创建券 - 成功")
    void testCreateVoucher_Success() {
        when(voucherService.createVoucher(voucher)).thenReturn(voucher);

        ResponseEntity<ApiResponse<Voucher>> response = voucherController.createVoucher(voucher);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Voucher created successfully", response.getBody().getMessage());
        assertEquals(voucher, response.getBody().getData());
        verify(voucherService).createVoucher(voucher);
    }

    @Test
    @DisplayName("测试标记券为已使用")
    void testUseVoucher() {
        ClaimVoucherRequest request = new ClaimVoucherRequest("testuser", "VOUCHER123");

        ResponseEntity<ApiResponse<String>> response = voucherController.useVoucher(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Voucher marked as used successfully", response.getBody().getMessage());
        assertEquals("OK", response.getBody().getData());
        verify(voucherService).markVoucherAsUsed("testuser", "VOUCHER123");
    }

    @Test
    @DisplayName("测试获取当前库存")
    void testGetCurrentInventory() {
        when(voucherService.getCurrentInventory(1L)).thenReturn(50L);

        ResponseEntity<ApiResponse<Long>> response = voucherController.getCurrentInventory(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Current inventory retrieved successfully", response.getBody().getMessage());
        assertEquals(Long.valueOf(50L), response.getBody().getData());
        verify(voucherService).getCurrentInventory(1L);
    }

    @Test
    @DisplayName("验证控制器映射路径")
    void testControllerMapping() {
        // 验证类级别的请求映射
        assertEquals(true, voucherController.getClass().isAnnotationPresent(org.springframework.web.bind.annotation.RestController.class));
        assertEquals(true, voucherController.getClass().isAnnotationPresent(org.springframework.web.bind.annotation.RequestMapping.class));
        
        org.springframework.web.bind.annotation.RequestMapping mapping = 
            voucherController.getClass().getAnnotation(org.springframework.web.bind.annotation.RequestMapping.class);
        assertEquals("/api/vouchers", mapping.value()[0]);
    }
}