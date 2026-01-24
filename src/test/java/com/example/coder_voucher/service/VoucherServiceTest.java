package com.example.coder_voucher.service;

import com.example.coder_voucher.entity.User;
import com.example.coder_voucher.entity.UserVoucher;
import com.example.coder_voucher.entity.Voucher;
import com.example.coder_voucher.exception.*;
import com.example.coder_voucher.repository.UserRepository;
import com.example.coder_voucher.repository.UserVoucherRepository;
import com.example.coder_voucher.repository.VoucherRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import static org.mockito.Mockito.when;

@DisplayName("VoucherService 测试")
class VoucherServiceTest {

    @Mock
    private VoucherRepository voucherRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private VoucherInventoryService voucherInventoryService;

    @Mock
    private UserVoucherRepository userVoucherRepository;

    @InjectMocks
    private VoucherService voucherService;

    private User user;
    private Voucher voucher;
    private UserVoucher userVoucher;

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
    @DisplayName("测试领取券成功")
    void testClaimVoucher_Success() {
        // 模拟查找用户和券
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(voucherRepository.findByCode("VOUCHER123")).thenReturn(Optional.of(voucher));
        doNothing().when(voucherInventoryService).syncInventoryWithDatabase(voucher);
        
        // 模拟成功领取
        VoucherInventoryService.VoucherClaimResult claimResult = 
            VoucherInventoryService.VoucherClaimResult.fromCode(50L);
        when(voucherInventoryService.claimVoucher(eq(1L), any(Voucher.class))).thenReturn(claimResult);
        
        when(userVoucherRepository.save(any(UserVoucher.class))).thenReturn(userVoucher);
        when(voucherRepository.save(any(Voucher.class))).thenReturn(voucher);

        UserVoucher result = voucherService.claimVoucher("testuser", "VOUCHER123");

        assertNotNull(result);
        assertEquals(user.getId(), result.getUser().getId());
        assertEquals(voucher.getId(), result.getVoucher().getId());
        verify(userRepository).findByUsername("testuser");
        verify(voucherRepository).findByCode("VOUCHER123");
        verify(voucherInventoryService).claimVoucher(eq(1L), any(Voucher.class));
        verify(userVoucherRepository).save(any(UserVoucher.class));
        verify(voucherRepository).save(any(Voucher.class));
    }

    @Test
    @DisplayName("测试领取券失败 - 用户不存在")
    void testClaimVoucher_UserNotFound() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {
            voucherService.claimVoucher("nonexistent", "VOUCHER123");
        });

        verify(userRepository).findByUsername("nonexistent");
        verify(voucherRepository, never()).findByCode(anyString());
    }

    @Test
    @DisplayName("测试领取券失败 - 券不存在")
    void testClaimVoucher_VoucherNotFound() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(voucherRepository.findByCode("NONEXISTENT")).thenReturn(Optional.empty());

        assertThrows(VoucherNotFoundException.class, () -> {
            voucherService.claimVoucher("testuser", "NONEXISTENT");
        });

        verify(userRepository).findByUsername("testuser");
        verify(voucherRepository).findByCode("NONEXISTENT");
    }

    @Test
    @DisplayName("测试领取券失败 - 券非活跃状态")
    void testClaimVoucher_InactiveVoucher() {
        voucher.setStatus(Voucher.VoucherStatus.INACTIVE);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(voucherRepository.findByCode("VOUCHER123")).thenReturn(Optional.of(voucher));

        assertThrows(VoucherNotAvailableException.class, () -> {
            voucherService.claimVoucher("testuser", "VOUCHER123");
        });

        verify(userRepository).findByUsername("testuser");
        verify(voucherRepository).findByCode("VOUCHER123");
        verify(voucherInventoryService, never()).claimVoucher(anyLong(), any(Voucher.class));
    }

    @Test
    @DisplayName("测试领取券失败 - Redis操作失败")
    void testClaimVoucher_RedisFailure() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(voucherRepository.findByCode("VOUCHER123")).thenReturn(Optional.of(voucher));
        doNothing().when(voucherInventoryService).syncInventoryWithDatabase(voucher);

        VoucherInventoryService.VoucherClaimResult claimResult = 
            VoucherInventoryService.VoucherClaimResult.fromCode(-5L);
        when(voucherInventoryService.claimVoucher(eq(1L), any(Voucher.class))).thenReturn(claimResult);

        assertThrows(VoucherNotAvailableException.class, () -> {
            voucherService.claimVoucher("testuser", "VOUCHER123");
        });

        verify(userRepository).findByUsername("testuser");
        verify(voucherRepository).findByCode("VOUCHER123");
        verify(voucherInventoryService).claimVoucher(eq(1L), any(Voucher.class));
    }

    @Test
    @DisplayName("测试回滚券成功")
    void testRollbackVoucher_Success() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(voucherRepository.findByCode("VOUCHER123")).thenReturn(Optional.of(voucher));
        when(userVoucherRepository.findByUserAndVoucher(user, voucher)).thenReturn(Optional.of(userVoucher));

        VoucherInventoryService.VoucherRollbackResult rollbackResult = 
            VoucherInventoryService.VoucherRollbackResult.fromCode(51L);
        when(voucherInventoryService.rollbackVoucher(eq(1L), any(Voucher.class))).thenReturn(rollbackResult);
        
        when(userVoucherRepository.save(any(UserVoucher.class))).thenReturn(userVoucher);
        when(voucherRepository.save(any(Voucher.class))).thenReturn(voucher);

        UserVoucher result = voucherService.rollbackVoucher("testuser", "VOUCHER123");

        assertNotNull(result);
        verify(userRepository).findByUsername("testuser");
        verify(voucherRepository).findByCode("VOUCHER123");
        verify(userVoucherRepository).findByUserAndVoucher(user, voucher);
        verify(voucherInventoryService).rollbackVoucher(eq(1L), any(Voucher.class));
        verify(userVoucherRepository).save(any(UserVoucher.class));
    }

    @Test
    @DisplayName("测试回滚券失败 - 用户不存在")
    void testRollbackVoucher_UserNotFound() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {
            voucherService.rollbackVoucher("nonexistent", "VOUCHER123");
        });

        verify(userRepository).findByUsername("nonexistent");
    }

    @Test
    @DisplayName("测试回滚券失败 - 券不存在")
    void testRollbackVoucher_VoucherNotFound() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(voucherRepository.findByCode("NONEXISTENT")).thenReturn(Optional.empty());

        assertThrows(VoucherNotFoundException.class, () -> {
            voucherService.rollbackVoucher("testuser", "NONEXISTENT");
        });

        verify(userRepository).findByUsername("testuser");
        verify(voucherRepository).findByCode("NONEXISTENT");
    }

    @Test
    @DisplayName("测试回滚券失败 - 用户未领取券")
    void testRollbackVoucher_NotClaimed() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(voucherRepository.findByCode("VOUCHER123")).thenReturn(Optional.of(voucher));
        when(userVoucherRepository.findByUserAndVoucher(user, voucher)).thenReturn(Optional.empty());

        assertThrows(VoucherCannotBeRollbackException.class, () -> {
            voucherService.rollbackVoucher("testuser", "VOUCHER123");
        });

        verify(userRepository).findByUsername("testuser");
        verify(voucherRepository).findByCode("VOUCHER123");
        verify(userVoucherRepository).findByUserAndVoucher(user, voucher);
    }

    @Test
    @DisplayName("测试获取可用券列表")
    void testGetAvailableVouchers() {
        List<Voucher> expectedVouchers = Arrays.asList(voucher);
        when(voucherRepository.findAvailableVouchers(any(LocalDateTime.class))).thenReturn(expectedVouchers);

        List<Voucher> result = voucherService.getAvailableVouchers();

        assertEquals(expectedVouchers.size(), result.size());
        assertEquals(expectedVouchers.get(0).getId(), result.get(0).getId());
        verify(voucherRepository).findAvailableVouchers(any(LocalDateTime.class));
    }

    @Test
    @DisplayName("测试获取用户券列表")
    void testGetUserVouchers() {
        List<UserVoucher> expectedUserVouchers = Arrays.asList(userVoucher);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(userVoucherRepository.findByUserOrderByClaimedAtDesc(user)).thenReturn(expectedUserVouchers);

        List<UserVoucher> result = voucherService.getUserVouchers("testuser");

        assertEquals(expectedUserVouchers.size(), result.size());
        verify(userRepository).findByUsername("testuser");
        verify(userVoucherRepository).findByUserOrderByClaimedAtDesc(user);
    }

    @Test
    @DisplayName("测试获取用户券列表 - 用户不存在")
    void testGetUserVouchers_UserNotFound() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {
            voucherService.getUserVouchers("nonexistent");
        });

        verify(userRepository).findByUsername("nonexistent");
    }

    @Test
    @DisplayName("测试获取可回滚券列表")
    void testGetRollbackableVouchers() {
        List<UserVoucher> expectedUserVouchers = Arrays.asList(userVoucher);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(userVoucherRepository.findRollbackableVouchersByUser(user)).thenReturn(expectedUserVouchers);

        List<UserVoucher> result = voucherService.getRollbackableVouchers("testuser");

        assertEquals(expectedUserVouchers.size(), result.size());
        verify(userRepository).findByUsername("testuser");
        verify(userVoucherRepository).findRollbackableVouchersByUser(user);
    }

    @Test
    @DisplayName("测试获取券信息")
    void testGetVoucherByCode() {
        when(voucherRepository.findByCode("VOUCHER123")).thenReturn(Optional.of(voucher));

        Voucher result = voucherService.getVoucherByCode("VOUCHER123");

        assertEquals(voucher.getId(), result.getId());
        verify(voucherRepository).findByCode("VOUCHER123");
    }

    @Test
    @DisplayName("测试获取券信息 - 券不存在")
    void testGetVoucherByCode_NotFound() {
        when(voucherRepository.findByCode("NONEXISTENT")).thenReturn(Optional.empty());

        assertThrows(VoucherNotFoundException.class, () -> {
            voucherService.getVoucherByCode("NONEXISTENT");
        });

        verify(voucherRepository).findByCode("NONEXISTENT");
    }

    @Test
    @DisplayName("测试创建券成功")
    void testCreateVoucher_Success() {
        when(voucherRepository.existsByCode("NEWVOUCHER")).thenReturn(false);
        when(voucherRepository.save(voucher)).thenReturn(voucher);
        when(voucherInventoryService.initVoucherInventory(voucher)).thenReturn(100L);

        Voucher result = voucherService.createVoucher(voucher);

        assertNotNull(result);
        assertEquals(voucher.getId(), result.getId());
        verify(voucherRepository).existsByCode("VOUCHER123");
        verify(voucherRepository).save(voucher);
        verify(voucherInventoryService).initVoucherInventory(voucher);
    }

    @Test
    @DisplayName("测试创建券失败 - 券码已存在")
    void testCreateVoucher_CodeExists() {
        when(voucherRepository.existsByCode("VOUCHER123")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> {
            voucherService.createVoucher(voucher);
        });

        verify(voucherRepository).existsByCode("VOUCHER123");
        verify(voucherRepository, never()).save(any(Voucher.class));
    }

    @Test
    @DisplayName("测试获取所有券")
    void testGetAllVouchers() {
        List<Voucher> expectedVouchers = Arrays.asList(voucher);
        when(voucherRepository.findAll()).thenReturn(expectedVouchers);

        List<Voucher> result = voucherService.getAllVouchers();

        assertEquals(expectedVouchers.size(), result.size());
        verify(voucherRepository).findAll();
    }

    @Test
    @DisplayName("测试标记券为已使用")
    void testMarkVoucherAsUsed() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(voucherRepository.findByCode("VOUCHER123")).thenReturn(Optional.of(voucher));
        when(userVoucherRepository.findByUserAndVoucher(user, voucher)).thenReturn(Optional.of(userVoucher));
        when(userVoucherRepository.save(userVoucher)).thenReturn(userVoucher);

        assertDoesNotThrow(() -> {
            voucherService.markVoucherAsUsed("testuser", "VOUCHER123");
        });

        verify(userRepository).findByUsername("testuser");
        verify(voucherRepository).findByCode("VOUCHER123");
        verify(userVoucherRepository).findByUserAndVoucher(user, voucher);
        verify(userVoucherRepository).save(userVoucher);
        verify(voucherInventoryService).markVoucherAsUsed(eq(1L), eq("VOUCHER123"));
    }

    @Test
    @DisplayName("测试标记券为已使用 - 用户不存在")
    void testMarkVoucherAsUsed_UserNotFound() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {
            voucherService.markVoucherAsUsed("nonexistent", "VOUCHER123");
        });

        verify(userRepository).findByUsername("nonexistent");
    }

    @Test
    @DisplayName("测试标记券为已使用 - 券不存在")
    void testMarkVoucherAsUsed_VoucherNotFound() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(voucherRepository.findByCode("NONEXISTENT")).thenReturn(Optional.empty());

        assertThrows(VoucherNotFoundException.class, () -> {
            voucherService.markVoucherAsUsed("testuser", "NONEXISTENT");
        });

        verify(userRepository).findByUsername("testuser");
        verify(voucherRepository).findByCode("NONEXISTENT");
    }

    @Test
    @DisplayName("测试标记券为已使用 - 用户未领取券")
    void testMarkVoucherAsUsed_NotClaimed() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(voucherRepository.findByCode("VOUCHER123")).thenReturn(Optional.of(voucher));
        when(userVoucherRepository.findByUserAndVoucher(user, voucher)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            voucherService.markVoucherAsUsed("testuser", "VOUCHER123");
        });

        verify(userRepository).findByUsername("testuser");
        verify(voucherRepository).findByCode("VOUCHER123");
        verify(userVoucherRepository).findByUserAndVoucher(user, voucher);
    }

    @Test
    @DisplayName("测试获取当前库存")
    void testGetCurrentInventory() {
        when(voucherInventoryService.getCurrentInventory(1L)).thenReturn(50L);

        Long result = voucherService.getCurrentInventory(1L);

        assertEquals(Long.valueOf(50L), result);
        verify(voucherInventoryService).getCurrentInventory(1L);
    }
}