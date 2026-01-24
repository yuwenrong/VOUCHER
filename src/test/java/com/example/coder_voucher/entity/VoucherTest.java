package com.example.coder_voucher.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@DisplayName("Voucher Entity 测试")
class VoucherTest {

    private Voucher voucher;

    @BeforeEach
    void setUp() {
        voucher = new Voucher();
    }

    @Test
    @DisplayName("测试默认构造函数")
    void testDefaultConstructor() {
        Voucher newVoucher = new Voucher();
        assertNotNull(newVoucher.getCreatedAt());
        assertEquals(Voucher.VoucherStatus.ACTIVE, newVoucher.getStatus());
        assertEquals(Integer.valueOf(0), newVoucher.getClaimedQuantity());
    }

    @Test
    @DisplayName("测试带参数的构造函数")
    void testParameterizedConstructor() {
        String code = "VOUCHER123";
        String name = "Test Voucher";
        String description = "Test Description";
        BigDecimal discountAmount = new BigDecimal("10.00");
        String discountType = "FIXED";
        BigDecimal minimumOrderAmount = new BigDecimal("50.00");
        Integer totalQuantity = 100;
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
        LocalDateTime endTime = LocalDateTime.now().plusDays(30);

        Voucher newVoucher = new Voucher(code, name, description, discountAmount, discountType,
                minimumOrderAmount, totalQuantity, startTime, endTime);

        assertEquals(code, newVoucher.getCode());
        assertEquals(name, newVoucher.getName());
        assertEquals(description, newVoucher.getDescription());
        assertEquals(discountAmount, newVoucher.getDiscountAmount());
        assertEquals(discountType, newVoucher.getDiscountType());
        assertEquals(minimumOrderAmount, newVoucher.getMinimumOrderAmount());
        assertEquals(totalQuantity, newVoucher.getTotalQuantity());
        assertEquals(startTime, newVoucher.getStartTime());
        assertEquals(endTime, newVoucher.getEndTime());
        assertNotNull(newVoucher.getCreatedAt());
        assertEquals(Voucher.VoucherStatus.ACTIVE, newVoucher.getStatus());
    }

    @Test
    @DisplayName("测试 Getter 和 Setter 方法")
    void testGettersAndSetters() {
        Long id = 1L;
        String code = "VOUCHER123";
        String name = "Test Voucher";
        String description = "Test Description";
        BigDecimal discountAmount = new BigDecimal("10.00");
        String discountType = "PERCENTAGE";
        BigDecimal minimumOrderAmount = new BigDecimal("100.00");
        Integer totalQuantity = 50;
        Integer claimedQuantity = 10;
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
        LocalDateTime endTime = LocalDateTime.now().plusDays(30);
        LocalDateTime createdAt = LocalDateTime.now().minusDays(1);
        LocalDateTime updatedAt = LocalDateTime.now();
        Voucher.VoucherStatus status = Voucher.VoucherStatus.INACTIVE;

        voucher.setId(id);
        voucher.setCode(code);
        voucher.setName(name);
        voucher.setDescription(description);
        voucher.setDiscountAmount(discountAmount);
        voucher.setDiscountType(discountType);
        voucher.setMinimumOrderAmount(minimumOrderAmount);
        voucher.setTotalQuantity(totalQuantity);
        voucher.setClaimedQuantity(claimedQuantity);
        voucher.setStartTime(startTime);
        voucher.setEndTime(endTime);
        voucher.setCreatedAt(createdAt);
        voucher.setUpdatedAt(updatedAt);
        voucher.setStatus(status);

        assertEquals(id, voucher.getId());
        assertEquals(code, voucher.getCode());
        assertEquals(name, voucher.getName());
        assertEquals(description, voucher.getDescription());
        assertEquals(discountAmount, voucher.getDiscountAmount());
        assertEquals(discountType, voucher.getDiscountType());
        assertEquals(minimumOrderAmount, voucher.getMinimumOrderAmount());
        assertEquals(totalQuantity, voucher.getTotalQuantity());
        assertEquals(claimedQuantity, voucher.getClaimedQuantity());
        assertEquals(startTime, voucher.getStartTime());
        assertEquals(endTime, voucher.getEndTime());
        assertEquals(createdAt, voucher.getCreatedAt());
        assertEquals(updatedAt, voucher.getUpdatedAt());
        assertEquals(status, voucher.getStatus());
    }

    @Test
    @DisplayName("测试 isAvailable 方法 - 有效券")
    void testIsAvailable_ValidVoucher() {
        LocalDateTime now = LocalDateTime.now();
        voucher.setStatus(Voucher.VoucherStatus.ACTIVE);
        voucher.setStartTime(now.minusHours(1));
        voucher.setEndTime(now.plusHours(1));
        voucher.setTotalQuantity(10);
        voucher.setClaimedQuantity(5); // 未售完

        assertTrue(voucher.isAvailable());
    }

    @Test
    @DisplayName("测试 isAvailable 方法 - 非活跃券")
    void testIsAvailable_InactiveVoucher() {
        LocalDateTime now = LocalDateTime.now();
        voucher.setStatus(Voucher.VoucherStatus.INACTIVE);
        voucher.setStartTime(now.minusHours(1));
        voucher.setEndTime(now.plusHours(1));
        voucher.setTotalQuantity(10);
        voucher.setClaimedQuantity(5);

        assertFalse(voucher.isAvailable());
    }

    @Test
    @DisplayName("测试 isAvailable 方法 - 尚未开始")
    void testIsAvailable_NotStartedVoucher() {
        LocalDateTime now = LocalDateTime.now();
        voucher.setStatus(Voucher.VoucherStatus.ACTIVE);
        voucher.setStartTime(now.plusHours(1)); // 还没到开始时间
        voucher.setEndTime(now.plusHours(2));
        voucher.setTotalQuantity(10);
        voucher.setClaimedQuantity(5);

        assertFalse(voucher.isAvailable());
    }

    @Test
    @DisplayName("测试 isAvailable 方法 - 已过期")
    void testIsAvailable_ExpiredVoucher() {
        LocalDateTime now = LocalDateTime.now();
        voucher.setStatus(Voucher.VoucherStatus.ACTIVE);
        voucher.setStartTime(now.minusHours(2));
        voucher.setEndTime(now.minusHours(1)); // 已过期
        voucher.setTotalQuantity(10);
        voucher.setClaimedQuantity(5);

        assertFalse(voucher.isAvailable());
    }

    @Test
    @DisplayName("测试 isAvailable 方法 - 售罄")
    void testIsAvailable_SoldOutVoucher() {
        LocalDateTime now = LocalDateTime.now();
        voucher.setStatus(Voucher.VoucherStatus.ACTIVE);
        voucher.setStartTime(now.minusHours(1));
        voucher.setEndTime(now.plusHours(1));
        voucher.setTotalQuantity(5); // 总数为5
        voucher.setClaimedQuantity(5); // 已全部被领取

        assertFalse(voucher.isAvailable());
    }

    @Test
    @DisplayName("测试 getAvailableQuantity 方法")
    void testGetAvailableQuantity() {
        voucher.setTotalQuantity(100);
        voucher.setClaimedQuantity(30);

        assertEquals(Integer.valueOf(70), voucher.getAvailableQuantity());
    }

    @Test
    @DisplayName("测试 preUpdate 方法")
    void testPreUpdate() {
        voucher.preUpdate();
        assertNotNull(voucher.getUpdatedAt());
    }

    @Test
    @DisplayName("测试券状态枚举")
    void testVoucherStatusEnum() {
        Voucher.VoucherStatus[] statuses = Voucher.VoucherStatus.values();
        assertEquals(3, statuses.length);
        assertTrue(java.util.Arrays.asList(statuses).contains(Voucher.VoucherStatus.ACTIVE));
        assertTrue(java.util.Arrays.asList(statuses).contains(Voucher.VoucherStatus.INACTIVE));
        assertTrue(java.util.Arrays.asList(statuses).contains(Voucher.VoucherStatus.EXPIRED));
    }
}