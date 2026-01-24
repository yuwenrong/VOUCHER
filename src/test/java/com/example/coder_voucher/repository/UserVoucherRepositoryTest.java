package com.example.coder_voucher.repository;

import com.example.coder_voucher.entity.User;
import com.example.coder_voucher.entity.UserVoucher;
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
@DisplayName("UserVoucherRepository 测试")
class UserVoucherRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserVoucherRepository userVoucherRepository;

    private User user;
    private Voucher voucher;

    @BeforeEach
    void setUp() {
        user = new User("testuser", "test@example.com", "Test User");
        voucher = new Voucher("VOUCHER123", "Test Voucher", "Description",
                              BigDecimal.TEN, "FIXED", BigDecimal.ZERO, 100,
                              LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1));
        entityManager.persist(user);
        entityManager.persist(voucher);
        entityManager.flush();
    }

    @Test
    @DisplayName("测试保存用户券")
    void testSaveUserVoucher() {
        UserVoucher userVoucher = new UserVoucher(user, voucher);
        UserVoucher savedUserVoucher = userVoucherRepository.save(userVoucher);

        assertNotNull(savedUserVoucher.getId());
        assertEquals(user.getId(), savedUserVoucher.getUser().getId());
        assertEquals(voucher.getId(), savedUserVoucher.getVoucher().getId());
        assertEquals(UserVoucher.ClaimStatus.CLAIMED, savedUserVoucher.getStatus());
    }

    @Test
    @DisplayName("测试通过ID查找用户券")
    void testFindById() {
        UserVoucher userVoucher = new UserVoucher(user, voucher);
        UserVoucher savedUserVoucher = entityManager.persistAndFlush(userVoucher);

        Optional<UserVoucher> foundUserVoucher = userVoucherRepository.findById(savedUserVoucher.getId());

        assertTrue(foundUserVoucher.isPresent());
        assertEquals(user.getId(), foundUserVoucher.get().getUser().getId());
        assertEquals(voucher.getId(), foundUserVoucher.get().getVoucher().getId());
    }

    @Test
    @DisplayName("测试通过用户查找用户券")
    void testFindByUser() {
        UserVoucher userVoucher1 = new UserVoucher(user, voucher);
        UserVoucher userVoucher2 = new UserVoucher(user, new Voucher("VOUCHER456", "Another Voucher", "Description",
                                                                     BigDecimal.TEN, "FIXED", BigDecimal.ZERO, 50,
                                                                     LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1)));
        entityManager.persist(userVoucher2.getVoucher());
        entityManager.flush();
        entityManager.persistAndFlush(userVoucher1);
        entityManager.persistAndFlush(userVoucher2);

        List<UserVoucher> userVouchers = userVoucherRepository.findByUserOrderByClaimedAtDesc(user);

        assertEquals(2, userVouchers.size());
        assertTrue(userVouchers.stream().allMatch(uc -> uc.getUser().getId().equals(user.getId())));
    }

    @Test
    @DisplayName("测试通过用户和券查找特定记录")
    void testFindByUserAndVoucher() {
        UserVoucher userVoucher = new UserVoucher(user, voucher);
        entityManager.persistAndFlush(userVoucher);

        Optional<UserVoucher> foundUserVoucher = userVoucherRepository.findByUserAndVoucher(user, voucher);

        assertTrue(foundUserVoucher.isPresent());
        assertEquals(user.getId(), foundUserVoucher.get().getUser().getId());
        assertEquals(voucher.getId(), foundUserVoucher.get().getVoucher().getId());
    }

    @Test
    @DisplayName("测试检查用户是否已领取特定券")
    void testExistsByUserAndVoucherAndStatus() {
        UserVoucher userVoucher = new UserVoucher(user, voucher);
        userVoucher.setStatus(UserVoucher.ClaimStatus.CLAIMED);
        entityManager.persistAndFlush(userVoucher);

        boolean exists = userVoucherRepository.existsByUserAndVoucherAndStatus(user, voucher, UserVoucher.ClaimStatus.CLAIMED);
        boolean notExists = userVoucherRepository.existsByUserAndVoucherAndStatus(user, voucher, UserVoucher.ClaimStatus.USED);

        assertTrue(exists);
        assertFalse(notExists);
    }

    @Test
    @DisplayName("测试通过状态查找用户券")
    void testFindByStatus() {
        UserVoucher userVoucher1 = new UserVoucher(user, voucher);
        userVoucher1.setStatus(UserVoucher.ClaimStatus.CLAIMED);
        
        User anotherUser = new User("anotheruser", "another@example.com", "Another User");
        entityManager.persist(anotherUser);
        entityManager.flush();
        
        UserVoucher userVoucher2 = new UserVoucher(anotherUser, voucher);
        userVoucher2.setStatus(UserVoucher.ClaimStatus.USED);
        
        entityManager.persistAndFlush(userVoucher1);
        entityManager.persistAndFlush(userVoucher2);

        List<UserVoucher> claimedVouchers = userVoucherRepository.findByStatus(UserVoucher.ClaimStatus.CLAIMED);
        List<UserVoucher> usedVouchers = userVoucherRepository.findByStatus(UserVoucher.ClaimStatus.USED);

        assertEquals(1, claimedVouchers.size());
        assertEquals(1, usedVouchers.size());
        assertEquals(UserVoucher.ClaimStatus.CLAIMED, claimedVouchers.get(0).getStatus());
        assertEquals(UserVoucher.ClaimStatus.USED, usedVouchers.get(0).getStatus());
    }

    @Test
    @DisplayName("测试查找可回滚的券")
    void testFindRollbackableVouchersByUser() {
        UserVoucher userVoucher1 = new UserVoucher(user, voucher);
        userVoucher1.setStatus(UserVoucher.ClaimStatus.CLAIMED);
        userVoucher1.setUsedAt(null); // 未使用，可回滚
        
        UserVoucher userVoucher2 = new UserVoucher(user, new Voucher("VOUCHER456", "Another Voucher", "Description",
                                                                     BigDecimal.TEN, "FIXED", BigDecimal.ZERO, 50,
                                                                     LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1)));
        userVoucher2.setStatus(UserVoucher.ClaimStatus.USED); // 已使用，不可回滚
        entityManager.persist(userVoucher2.getVoucher());
        entityManager.flush();
        
        entityManager.persistAndFlush(userVoucher1);
        entityManager.persistAndFlush(userVoucher2);

        List<UserVoucher> rollbackableVouchers = userVoucherRepository.findRollbackableVouchersByUser(user);

        assertEquals(1, rollbackableVouchers.size());
        assertEquals(UserVoucher.ClaimStatus.CLAIMED, rollbackableVouchers.get(0).getStatus());
        assertNull(rollbackableVouchers.get(0).getUsedAt());
    }

    @Test
    @DisplayName("测试统计已领取的券数量")
    void testCountClaimedVouchers() {
        UserVoucher userVoucher1 = new UserVoucher(user, voucher);
        userVoucher1.setStatus(UserVoucher.ClaimStatus.CLAIMED);
        
        User anotherUser = new User("anotheruser", "another@example.com", "Another User");
        entityManager.persist(anotherUser);
        entityManager.flush();
        
        UserVoucher userVoucher2 = new UserVoucher(anotherUser, voucher);
        userVoucher2.setStatus(UserVoucher.ClaimStatus.USED);
        
        entityManager.persistAndFlush(userVoucher1);
        entityManager.persistAndFlush(userVoucher2);

        Long count = userVoucherRepository.countClaimedVouchers(voucher);

        assertEquals(2L, count);
    }

    @Test
    @DisplayName("测试通过用户和状态查找")
    void testFindByUserAndStatus() {
        UserVoucher userVoucher1 = new UserVoucher(user, voucher);
        userVoucher1.setStatus(UserVoucher.ClaimStatus.CLAIMED);
        
        UserVoucher userVoucher2 = new UserVoucher(user, new Voucher("VOUCHER456", "Another Voucher", "Description",
                                                                     BigDecimal.TEN, "FIXED", BigDecimal.ZERO, 50,
                                                                     LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1)));
        userVoucher2.setStatus(UserVoucher.ClaimStatus.USED);
        entityManager.persist(userVoucher2.getVoucher());
        entityManager.flush();
        
        entityManager.persistAndFlush(userVoucher1);
        entityManager.persistAndFlush(userVoucher2);

        List<UserVoucher> claimedByUser = userVoucherRepository.findByUserAndStatus(user, UserVoucher.ClaimStatus.CLAIMED);
        List<UserVoucher> usedByUser = userVoucherRepository.findByUserAndStatus(user, UserVoucher.ClaimStatus.USED);

        assertEquals(1, claimedByUser.size());
        assertEquals(1, usedByUser.size());
        assertEquals(UserVoucher.ClaimStatus.CLAIMED, claimedByUser.get(0).getStatus());
        assertEquals(UserVoucher.ClaimStatus.USED, usedByUser.get(0).getStatus());
    }

    @Test
    @DisplayName("测试删除用户券")
    void testDeleteUserVoucher() {
        UserVoucher userVoucher = new UserVoucher(user, voucher);
        UserVoucher savedUserVoucher = entityManager.persistAndFlush(userVoucher);
        Long userVoucherId = savedUserVoucher.getId();

        userVoucherRepository.deleteById(userVoucherId);

        Optional<UserVoucher> deletedUserVoucher = userVoucherRepository.findById(userVoucherId);
        assertFalse(deletedUserVoucher.isPresent());
    }
}