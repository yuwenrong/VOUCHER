package com.example.coder_voucher.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

@DisplayName("User Entity 测试")
class UserTest {

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
    }

    @Test
    @DisplayName("测试默认构造函数")
    void testDefaultConstructor() {
        User newUser = new User();
        assertNotNull(newUser.getCreatedAt());
        assertEquals(User.UserStatus.ACTIVE, newUser.getStatus());
    }

    @Test
    @DisplayName("测试带参数的构造函数")
    void testParameterizedConstructor() {
        User newUser = new User("testuser", "test@example.com", "Test User");
        assertEquals("testuser", newUser.getUsername());
        assertEquals("test@example.com", newUser.getEmail());
        assertEquals("Test User", newUser.getName());
        assertNotNull(newUser.getCreatedAt());
        assertEquals(User.UserStatus.ACTIVE, newUser.getStatus());
    }

    @Test
    @DisplayName("测试带电话参数的构造函数")
    void testConstructorWithPhone() {
        User newUser = new User("testuser", "test@example.com", "Test User", "123456789");
        assertEquals("testuser", newUser.getUsername());
        assertEquals("test@example.com", newUser.getEmail());
        assertEquals("Test User", newUser.getName());
        assertEquals("123456789", newUser.getPhone());
        assertNotNull(newUser.getCreatedAt());
        assertEquals(User.UserStatus.ACTIVE, newUser.getStatus());
    }

    @Test
    @DisplayName("测试 Getter 和 Setter 方法")
    void testGettersAndSetters() {
        Long id = 1L;
        String username = "testuser";
        String email = "test@example.com";
        String name = "Test User";
        String phone = "123456789";
        User.UserStatus status = User.UserStatus.INACTIVE;
        LocalDateTime createdAt = LocalDateTime.now().minusDays(1);
        LocalDateTime updatedAt = LocalDateTime.now();

        user.setId(id);
        user.setUsername(username);
        user.setEmail(email);
        user.setName(name);
        user.setPhone(phone);
        user.setStatus(status);
        user.setCreatedAt(createdAt);
        user.setUpdatedAt(updatedAt);

        assertEquals(id, user.getId());
        assertEquals(username, user.getUsername());
        assertEquals(email, user.getEmail());
        assertEquals(name, user.getName());
        assertEquals(phone, user.getPhone());
        assertEquals(status, user.getStatus());
        assertEquals(createdAt, user.getCreatedAt());
        assertEquals(updatedAt, user.getUpdatedAt());
    }

    @Test
    @DisplayName("测试 preUpdate 方法")
    void testPreUpdate() {
        user.preUpdate();
        assertNotNull(user.getUpdatedAt());
    }

    @Test
    @DisplayName("测试用户状态枚举")
    void testUserStatusEnum() {
        User.UserStatus[] statuses = User.UserStatus.values();
        assertEquals(3, statuses.length);
        assertTrue(java.util.Arrays.asList(statuses).contains(User.UserStatus.ACTIVE));
        assertTrue(java.util.Arrays.asList(statuses).contains(User.UserStatus.INACTIVE));
        assertTrue(java.util.Arrays.asList(statuses).contains(User.UserStatus.BLOCKED));
    }
}