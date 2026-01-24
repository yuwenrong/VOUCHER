package com.example.coder_voucher.service;

import com.example.coder_voucher.entity.Voucher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.SetOperations;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import static org.mockito.Mockito.when;

@DisplayName("VoucherInventoryService 测试")
class VoucherInventoryServiceTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private RedisScript<Long> claimVoucherScript;

    @Mock
    private RedisScript<Long> rollbackVoucherScript;

    @Mock
    private RedisScript<Long> initVoucherInventoryScript;

    @InjectMocks
    private VoucherInventoryService voucherInventoryService;

    private Voucher voucher;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        voucher = new Voucher("VOUCHER123", "Test Voucher", "Description",
                              BigDecimal.TEN, "FIXED", BigDecimal.ZERO, 100,
                              LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1));
        voucher.setId(1L);
    }

    @Test
    @DisplayName("测试初始化券库存")
    void testInitVoucherInventory() {
        when(redisTemplate.execute(eq(initVoucherInventoryScript), any(), any(Object[].class))).thenReturn(100L);

        Long result = voucherInventoryService.initVoucherInventory(voucher);

        assertEquals(Long.valueOf(100L), result);
        verify(redisTemplate).execute(eq(initVoucherInventoryScript), any(), any(Object[].class));
    }

    @Test
    @DisplayName("测试领取券成功")
    void testClaimVoucher_Success() {
        when(redisTemplate.execute(eq(claimVoucherScript), any(), any(Object[].class))).thenReturn(50L);

        VoucherInventoryService.VoucherClaimResult result = 
            voucherInventoryService.claimVoucher(1L, voucher);

        assertTrue(result.isSuccess());
        assertEquals("Voucher claimed successfully", result.getMessage());
        assertEquals(Long.valueOf(50L), result.getRemainingInventory());
        verify(redisTemplate).execute(eq(claimVoucherScript), any(), any(Object[].class));
    }

    @Test
    @DisplayName("测试领取券失败 - 券未开始")
    void testClaimVoucher_Failed_NotStarted() {
        when(redisTemplate.execute(eq(claimVoucherScript), any(), any(Object[].class))).thenReturn(-1L);

        VoucherInventoryService.VoucherClaimResult result = 
            voucherInventoryService.claimVoucher(1L, voucher);

        assertFalse(result.isSuccess());
        assertEquals("Voucher not started yet", result.getMessage());
        verify(redisTemplate).execute(eq(claimVoucherScript), any(), any(Object[].class));
    }

    @Test
    @DisplayName("测试领取券失败 - 券已过期")
    void testClaimVoucher_Failed_Expired() {
        when(redisTemplate.execute(eq(claimVoucherScript), any(), any(Object[].class))).thenReturn(-2L);

        VoucherInventoryService.VoucherClaimResult result = 
            voucherInventoryService.claimVoucher(1L, voucher);

        assertFalse(result.isSuccess());
        assertEquals("Voucher expired", result.getMessage());
        verify(redisTemplate).execute(eq(claimVoucherScript), any(), any(Object[].class));
    }

    @Test
    @DisplayName("测试领取券失败 - 用户已领取")
    void testClaimVoucher_Failed_AlreadyClaimed() {
        when(redisTemplate.execute(eq(claimVoucherScript), any(), any(Object[].class))).thenReturn(-3L);

        VoucherInventoryService.VoucherClaimResult result = 
            voucherInventoryService.claimVoucher(1L, voucher);

        assertFalse(result.isSuccess());
        assertEquals("User has already claimed this voucher", result.getMessage());
        verify(redisTemplate).execute(eq(claimVoucherScript), any(), any(Object[].class));
    }

    @Test
    @DisplayName("测试领取券失败 - 券不存在")
    void testClaimVoucher_Failed_NotFound() {
        when(redisTemplate.execute(eq(claimVoucherScript), any(), any(Object[].class))).thenReturn(-4L);

        VoucherInventoryService.VoucherClaimResult result = 
            voucherInventoryService.claimVoucher(1L, voucher);

        assertFalse(result.isSuccess());
        assertEquals("Voucher not found in inventory", result.getMessage());
        verify(redisTemplate).execute(eq(claimVoucherScript), any(), any(Object[].class));
    }

    @Test
    @DisplayName("测试领取券失败 - 券售罄")
    void testClaimVoucher_Failed_SoldOut() {
        when(redisTemplate.execute(eq(claimVoucherScript), any(), any(Object[].class))).thenReturn(-5L);

        VoucherInventoryService.VoucherClaimResult result = 
            voucherInventoryService.claimVoucher(1L, voucher);

        assertFalse(result.isSuccess());
        assertEquals("Voucher sold out", result.getMessage());
        verify(redisTemplate).execute(eq(claimVoucherScript), any(), any(Object[].class));
    }

    @Test
    @DisplayName("测试领取券失败 - Redis操作失败")
    void testClaimVoucher_Failed_RedisError() {
        when(redisTemplate.execute(eq(claimVoucherScript), any(), any(Object[].class))).thenReturn(null);

        VoucherInventoryService.VoucherClaimResult result = 
            voucherInventoryService.claimVoucher(1L, voucher);

        assertFalse(result.isSuccess());
        assertEquals("Unknown error: Redis operation failed", result.getMessage());
        verify(redisTemplate).execute(eq(claimVoucherScript), any(), any(Object[].class));
    }

    @Test
    @DisplayName("测试回滚券成功")
    void testRollbackVoucher_Success() {
        when(redisTemplate.execute(eq(rollbackVoucherScript), any(), any(Object[].class))).thenReturn(51L);

        VoucherInventoryService.VoucherRollbackResult result = 
            voucherInventoryService.rollbackVoucher(1L, voucher);

        assertTrue(result.isSuccess());
        assertEquals("Voucher rolled back successfully", result.getMessage());
        assertEquals(Long.valueOf(51L), result.getCurrentInventory());
        verify(redisTemplate).execute(eq(rollbackVoucherScript), any(), any(Object[].class));
    }

    @Test
    @DisplayName("测试回滚券失败 - 用户未领取")
    void testRollbackVoucher_Failed_NotClaimed() {
        when(redisTemplate.execute(eq(rollbackVoucherScript), any(), any(Object[].class))).thenReturn(-1L);

        VoucherInventoryService.VoucherRollbackResult result = 
            voucherInventoryService.rollbackVoucher(1L, voucher);

        assertFalse(result.isSuccess());
        assertEquals("User has not claimed this voucher", result.getMessage());
        verify(redisTemplate).execute(eq(rollbackVoucherScript), any(), any(Object[].class));
    }

    @Test
    @DisplayName("测试回滚券失败 - 券已被使用")
    void testRollbackVoucher_Failed_AlreadyUsed() {
        when(redisTemplate.execute(eq(rollbackVoucherScript), any(), any(Object[].class))).thenReturn(-2L);

        VoucherInventoryService.VoucherRollbackResult result = 
            voucherInventoryService.rollbackVoucher(1L, voucher);

        assertFalse(result.isSuccess());
        assertEquals("Voucher has already been used, cannot rollback", result.getMessage());
        verify(redisTemplate).execute(eq(rollbackVoucherScript), any(), any(Object[].class));
    }

    @Test
    @DisplayName("测试标记券为已使用")
    void testMarkVoucherAsUsed() {
        SetOperations<String, Object> setOperations = mock(SetOperations.class);
        when(redisTemplate.opsForSet()).thenReturn(setOperations);

        voucherInventoryService.markVoucherAsUsed(1L, "VOUCHER123");

        verify(setOperations).add(eq("user:used:1"), eq("VOUCHER123"));
    }

    @Test
    @DisplayName("测试获取当前库存 - 存在库存")
    void testGetCurrentInventory_Exists() {
        ValueOperations<String, Object> valueOps = mock(ValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.get("voucher:inventory:1")).thenReturn("50");

        Long result = voucherInventoryService.getCurrentInventory(1L);

        assertEquals(Long.valueOf(50L), result);
        verify(valueOps).get("voucher:inventory:1");
    }

    @Test
    @DisplayName("测试获取当前库存 - 不存在库存")
    void testGetCurrentInventory_NotExists() {
        ValueOperations<String, Object> valueOps = mock(ValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.get("voucher:inventory:1")).thenReturn(null);

        Long result = voucherInventoryService.getCurrentInventory(1L);

        assertEquals(Long.valueOf(0L), result);
        verify(valueOps).get("voucher:inventory:1");
    }

    @Test
    @DisplayName("测试同步库存与数据库 - 需要同步")
    void testSyncInventoryWithDatabase_NeedsSync() {
        // 模拟Redis库存为50，但根据数据库计算的应为60
        ValueOperations<String, Object> valueOps = mock(ValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.get("voucher:inventory:1")).thenReturn("50");

        when(redisTemplate.execute(eq(initVoucherInventoryScript), any(), any(Object[].class))).thenReturn(60L);

        // 设置券的总数量为100，已领取40
        voucher.setTotalQuantity(100);
        voucher.setClaimedQuantity(40);

        voucherInventoryService.syncInventoryWithDatabase(voucher);

        verify(redisTemplate).execute(eq(initVoucherInventoryScript), any(), any(Object[].class));
    }

    @Test
    @DisplayName("测试同步库存与数据库 - 无需同步")
    void testSyncInventoryWithDatabase_NoSyncNeeded() {
        // 模拟Redis库存为60，与数据库计算的一致
        ValueOperations<String, Object> valueOps = mock(ValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.get("voucher:inventory:1")).thenReturn("60");

        // 设置券的总数量为100，已领取40
        voucher.setTotalQuantity(100);
        voucher.setClaimedQuantity(40);

        voucherInventoryService.syncInventoryWithDatabase(voucher);

        // 验证没有调用initVoucherInventory
        verify(redisTemplate, never()).execute(eq(initVoucherInventoryScript), any(), any(Object[].class));
    }

    @Test
    @DisplayName("测试VoucherClaimResult的fromCode方法 - 成功")
    void testVoucherClaimResultFromCode_Success() {
        VoucherInventoryService.VoucherClaimResult result = 
            VoucherInventoryService.VoucherClaimResult.fromCode(50L);

        assertTrue(result.isSuccess());
        assertEquals("Voucher claimed successfully", result.getMessage());
        assertEquals(Long.valueOf(50L), result.getRemainingInventory());
    }

    @Test
    @DisplayName("测试VoucherClaimResult的fromCode方法 - 各种错误码")
    void testVoucherClaimResultFromCode_Errors() {
        // 测试各种错误码
        assertClaimResult(-1L, false, "Voucher not started yet", 0L);
        assertClaimResult(-2L, false, "Voucher expired", 0L);
        assertClaimResult(-3L, false, "User has already claimed this voucher", 0L);
        assertClaimResult(-4L, false, "Voucher not found in inventory", 0L);
        assertClaimResult(-5L, false, "Voucher sold out", 0L);
    }

    @Test
    @DisplayName("测试VoucherRollbackResult的fromCode方法 - 成功")
    void testVoucherRollbackResultFromCode_Success() {
        VoucherInventoryService.VoucherRollbackResult result = 
            VoucherInventoryService.VoucherRollbackResult.fromCode(50L);

        assertTrue(result.isSuccess());
        assertEquals("Voucher rolled back successfully", result.getMessage());
        assertEquals(Long.valueOf(50L), result.getCurrentInventory());
    }

    @Test
    @DisplayName("测试VoucherRollbackResult的fromCode方法 - 错误码")
    void testVoucherRollbackResultFromCode_Errors() {
        assertRollbackResult(-1L, false, "User has not claimed this voucher", 0L);
        assertRollbackResult(-2L, false, "Voucher has already been used, cannot rollback", 0L);
    }

    private void assertClaimResult(Long code, boolean expectedSuccess, String expectedMessage, Long expectedInventory) {
        VoucherInventoryService.VoucherClaimResult result = 
            VoucherInventoryService.VoucherClaimResult.fromCode(code);
        
        assertEquals(expectedSuccess, result.isSuccess());
        assertEquals(expectedMessage, result.getMessage());
        assertEquals(expectedInventory, result.getRemainingInventory());
    }

    private void assertRollbackResult(Long code, boolean expectedSuccess, String expectedMessage, Long expectedInventory) {
        VoucherInventoryService.VoucherRollbackResult result = 
            VoucherInventoryService.VoucherRollbackResult.fromCode(code);
        
        assertEquals(expectedSuccess, result.isSuccess());
        assertEquals(expectedMessage, result.getMessage());
        assertEquals(expectedInventory, result.getCurrentInventory());
    }
}