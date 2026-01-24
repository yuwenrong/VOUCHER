package com.example.coder_voucher.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

@DisplayName("UserVoucher Entity 测试")
class UserVoucherTest {

    private UserVoucher userVoucher;
    private User user;
    private Voucher voucher;

    @BeforeEach
    void setUp() {
        user = new User("testuser", "test@example.com", "Test User");
        voucher = new Voucher("VOUCHER123", "Test Voucher", "Description", 
                             java.math.BigDecimal.TEN, "FIXED", 
                             java.math.BigDecimal.ZERO, 100, 
                             LocalDateTime.now().minusDays(1), 
                             LocalDateTime.now().plusDays(1));
        userVoucher = new UserVoucher();
    }

    @Test
    @DisplayName("测试默认构造函数")
    void testDefaultConstructor() {
        UserVoucher newUserVoucher = new UserVoucher();
        assertNotNull(newUserVoucher.getClaimedAt());
        assertEquals(UserVoucher.ClaimStatus.CLAIMED, newUserVoucher.getStatus());
    }

    @Test
    @DisplayName("测试带参数的构造函数")
    void testParameterizedConstructor() {
        UserVoucher newUserVoucher = new UserVoucher(user, voucher);
        
        assertNotNull(newUserVoucher.getClaimedAt());
        assertEquals(user, newUserVoucher.getUser());
        assertEquals(voucher, newUserVoucher.getVoucher());
        assertEquals(UserVoucher.ClaimStatus.CLAIMED, newUserVoucher.getStatus());
    }

    @Test
    @DisplayName("测试 Getter 和 Setter 方法")
    void testGettersAndSetters() {
        Long id = 1L;
        LocalDateTime claimedAt = LocalDateTime.now().minusHours(1);
        LocalDateTime usedAt = LocalDateTime.now();
        LocalDateTime rollbackAt = LocalDateTime.now().plusHours(1);
        UserVoucher.ClaimStatus status = UserVoucher.ClaimStatus.USED;

        userVoucher.setId(id);
        userVoucher.setUser(user);
        userVoucher.setVoucher(voucher);
        userVoucher.setClaimedAt(claimedAt);
        userVoucher.setUsedAt(usedAt);
        userVoucher.setRollbackAt(rollbackAt);
        userVoucher.setStatus(status);

        assertEquals(id, userVoucher.getId());
        assertEquals(user, userVoucher.getUser());
        assertEquals(voucher, userVoucher.getVoucher());
        assertEquals(claimedAt, userVoucher.getClaimedAt());
        assertEquals(usedAt, userVoucher.getUsedAt());
        assertEquals(rollbackAt, userVoucher.getRollbackAt());
        assertEquals(status, userVoucher.getStatus());
    }

    @Test
    @DisplayName("测试 canBeRolledBack 方法 - 可以回滚")
    void testCanBeRolledBack_CanRollback() {
        userVoucher.setStatus(UserVoucher.ClaimStatus.CLAIMED);
        userVoucher.setUsedAt(null); // 未使用

        assertTrue(userVoucher.canBeRolledBack());
    }

    @Test
    @DisplayName("测试 canBeRolledBack 方法 - 已使用，不能回滚")
    void testCanBeRolledBack_CannotRollback_Used() {
        userVoucher.setStatus(UserVoucher.ClaimStatus.CLAIMED);
        userVoucher.setUsedAt(LocalDateTime.now()); // 已使用

        assertFalse(userVoucher.canBeRolledBack());
    }

    @Test
    @DisplayName("测试 canBeRolledBack 方法 - 非CLAIMED状态，不能回滚")
    void testCanBeRolledBack_CannotRollback_NotClaimed() {
        userVoucher.setStatus(UserVoucher.ClaimStatus.USED); // 不是CLAIMED状态
        userVoucher.setUsedAt(null);

        assertFalse(userVoucher.canBeRolledBack());
    }

    @Test
    @DisplayName("测试 rollback 方法 - 成功回滚")
    void testRollback_Success() {
        userVoucher.setStatus(UserVoucher.ClaimStatus.CLAIMED);
        userVoucher.setUsedAt(null);

        userVoucher.rollback();

        assertEquals(UserVoucher.ClaimStatus.ROLLBACK, userVoucher.getStatus());
        assertNotNull(userVoucher.getRollbackAt());
    }

    @Test
    @DisplayName("测试 rollback 方法 - 无法回滚的情况")
    void testRollback_CannotRollback() {
        userVoucher.setStatus(UserVoucher.ClaimStatus.USED); // 已使用状态
        UserVoucher.ClaimStatus originalStatus = userVoucher.getStatus();
        LocalDateTime originalRollbackAt = userVoucher.getRollbackAt();

        userVoucher.rollback(); // 应该不执行任何操作

        assertEquals(originalStatus, userVoucher.getStatus());
        assertEquals(originalRollbackAt, userVoucher.getRollbackAt());
    }

    @Test
    @DisplayName("测试 markAsUsed 方法 - 成功标记为已使用")
    void testMarkAsUsed_Success() {
        userVoucher.setStatus(UserVoucher.ClaimStatus.CLAIMED);

        userVoucher.markAsUsed();

        assertEquals(UserVoucher.ClaimStatus.USED, userVoucher.getStatus());
        assertNotNull(userVoucher.getUsedAt());
    }

    @Test
    @DisplayName("测试 markAsUsed 方法 - 非CLAIMED状态，不应改变")
    void testMarkAsUsed_NotClaimed() {
        userVoucher.setStatus(UserVoucher.ClaimStatus.USED);
        UserVoucher.ClaimStatus originalStatus = userVoucher.getStatus();
        LocalDateTime originalUsedAt = userVoucher.getUsedAt();

        userVoucher.markAsUsed(); // 应该不执行任何操作

        assertEquals(originalStatus, userVoucher.getStatus());
        assertEquals(originalUsedAt, userVoucher.getUsedAt());
    }

    @Test
    @DisplayName("测试用户券状态枚举")
    void testClaimStatusEnum() {
        UserVoucher.ClaimStatus[] statuses = UserVoucher.ClaimStatus.values();
        assertEquals(4, statuses.length);
        assertTrue(java.util.Arrays.asList(statuses).contains(UserVoucher.ClaimStatus.CLAIMED));
        assertTrue(java.util.Arrays.asList(statuses).contains(UserVoucher.ClaimStatus.USED));
        assertTrue(java.util.Arrays.asList(statuses).contains(UserVoucher.ClaimStatus.EXPIRED));
        assertTrue(java.util.Arrays.asList(statuses).contains(UserVoucher.ClaimStatus.ROLLBACK));
    }
}