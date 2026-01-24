package com.example.coder_voucher.repository;

import com.example.coder_voucher.entity.Voucher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@DataJpaTest
@DisplayName("VoucherRepository 测试")
class VoucherRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private VoucherRepository voucherRepository;

    private Voucher voucher1;
    private Voucher voucher2;

    @BeforeEach
    void setUp() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime future = now.plusDays(10);
        LocalDateTime past = now.minusDays(10);

        voucher1 = new Voucher("VOUCHER123", "Test Voucher 1", "Description 1",
                              BigDecimal.TEN, "FIXED", BigDecimal.ZERO, 100,
                              now.minusHours(1), future);
        voucher2 = new Voucher("VOUCHER456", "Test Voucher 2", "Description 2",
                              new BigDecimal("20.00"), "PERCENTAGE", new BigDecimal("100.00"), 50,
                              now.minusHours(2), future);
    }

    @Test
    @DisplayName("测试保存券")
    void testSaveVoucher() {
        Voucher savedVoucher = voucherRepository.save(voucher1);

        assertNotNull(savedVoucher.getId());
        assertEquals(voucher1.getCode(), savedVoucher.getCode());
        assertEquals(voucher1.getName(), savedVoucher.getName());
        assertEquals(voucher1.getDescription(), savedVoucher.getDescription());
    }

    @Test
    @DisplayName("测试通过ID查找券")
    void testFindById() {
        Voucher savedVoucher = entityManager.persistAndFlush(voucher1);

        Optional<Voucher> foundVoucher = voucherRepository.findById(savedVoucher.getId());

        assertTrue(foundVoucher.isPresent());
        assertEquals(savedVoucher.getCode(), foundVoucher.get().getCode());
        assertEquals(savedVoucher.getName(), foundVoucher.get().getName());
    }

    @Test
    @DisplayName("测试通过券码查找券")
    void testFindByCode() {
        entityManager.persistAndFlush(voucher1);

        Optional<Voucher> foundVoucher = voucherRepository.findByCode("VOUCHER123");

        assertTrue(foundVoucher.isPresent());
        assertEquals("VOUCHER123", foundVoucher.get().getCode());
        assertEquals("Test Voucher 1", foundVoucher.get().getName());
    }

    @Test
    @DisplayName("测试查找可用券")
    void testFindAvailableVouchers() {
        // 设置不同的状态和时间范围
        voucher1.setStatus(Voucher.VoucherStatus.ACTIVE);
        voucher2.setStatus(Voucher.VoucherStatus.INACTIVE);
        entityManager.persistAndFlush(voucher1);
        entityManager.persistAndFlush(voucher2);

        List<Voucher> availableVouchers = voucherRepository.findAvailableVouchers(LocalDateTime.now());

        assertEquals(1, availableVouchers.size());
        assertEquals("VOUCHER123", availableVouchers.get(0).getCode());
    }

    @Test
    @DisplayName("测试通过状态查找券")
    void testFindByStatus() {
        voucher1.setStatus(Voucher.VoucherStatus.ACTIVE);
        voucher2.setStatus(Voucher.VoucherStatus.INACTIVE);
        entityManager.persistAndFlush(voucher1);
        entityManager.persistAndFlush(voucher2);

        List<Voucher> activeVouchers = voucherRepository.findByStatus(Voucher.VoucherStatus.ACTIVE);
        List<Voucher> inactiveVouchers = voucherRepository.findByStatus(Voucher.VoucherStatus.INACTIVE);

        assertEquals(1, activeVouchers.size());
        assertEquals(1, inactiveVouchers.size());
        assertEquals("VOUCHER123", activeVouchers.get(0).getCode());
        assertEquals("VOUCHER456", inactiveVouchers.get(0).getCode());
    }

    @Test
    @DisplayName("测试查找过期的活跃券")
    void testFindExpiredActiveVouchers() {
        LocalDateTime now = LocalDateTime.now();
        voucher1.setStatus(Voucher.VoucherStatus.ACTIVE);
        voucher1.setEndTime(now.minusHours(1)); // 已过期但状态仍为ACTIVE
        voucher2.setStatus(Voucher.VoucherStatus.ACTIVE);
        voucher2.setEndTime(now.plusDays(1)); // 未过期
        entityManager.persistAndFlush(voucher1);
        entityManager.persistAndFlush(voucher2);

        List<Voucher> expiredVouchers = voucherRepository.findExpiredActiveVouchers(now);

        assertEquals(1, expiredVouchers.size());
        assertEquals("VOUCHER123", expiredVouchers.get(0).getCode());
    }

    @Test
    @DisplayName("测试检查券码是否存在")
    void testExistsByCode() {
        entityManager.persistAndFlush(voucher1);

        boolean exists = voucherRepository.existsByCode("VOUCHER123");
        boolean notExists = voucherRepository.existsByCode("NONEXISTENT");

        assertTrue(exists);
        assertFalse(notExists);
    }

    @Test
    @DisplayName("测试通过名称包含关键词查找券")
    void testFindByNameContainingIgnoreCase() {
        entityManager.persistAndFlush(voucher1);
        entityManager.persistAndFlush(voucher2);

        List<Voucher> vouchers = voucherRepository.findByNameContainingIgnoreCase("Voucher");

        assertEquals(2, vouchers.size());
        assertTrue(vouchers.stream().anyMatch(v -> v.getName().contains("Voucher")));
    }

    @Test
    @DisplayName("测试通过创建日期范围查找券")
    void testFindByCreatedAtBetween() {
        Voucher savedVoucher1 = entityManager.persistAndFlush(voucher1);
        Voucher savedVoucher2 = entityManager.persistAndFlush(voucher2);

        List<Voucher> vouchers = voucherRepository.findByCreatedAtBetween(
                LocalDateTime.now().minusMinutes(1),
                LocalDateTime.now().plusMinutes(1));

        assertTrue(vouchers.contains(savedVoucher1));
        assertTrue(vouchers.contains(savedVoucher2));
    }

    @Test
    @DisplayName("测试删除券")
    void testDeleteVoucher() {
        Voucher savedVoucher = entityManager.persistAndFlush(voucher1);
        Long voucherId = savedVoucher.getId();

        voucherRepository.deleteById(voucherId);

        Optional<Voucher> deletedVoucher = voucherRepository.findById(voucherId);
        assertFalse(deletedVoucher.isPresent());
    }

    @Test
    @DisplayName("测试更新券")
    void testUpdateVoucher() {
        Voucher savedVoucher = entityManager.persistAndFlush(voucher1);

        savedVoucher.setName("Updated Name");
        savedVoucher.setDescription("Updated Description");
        Voucher updatedVoucher = voucherRepository.save(savedVoucher);

        assertEquals("Updated Name", updatedVoucher.getName());
        assertEquals("Updated Description", updatedVoucher.getDescription());
    }
}