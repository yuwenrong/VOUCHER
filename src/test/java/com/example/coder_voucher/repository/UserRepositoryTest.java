package com.example.coder_voucher.repository;

import com.example.coder_voucher.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

@DataJpaTest
@DisplayName("UserRepository 测试")
class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {
        user1 = new User("testuser1", "test1@example.com", "Test User 1", "123456789");
        user2 = new User("testuser2", "test2@example.com", "Test User 2", "987654321");
    }

    @Test
    @DisplayName("测试保存用户")
    void testSaveUser() {
        User savedUser = userRepository.save(user1);

        assertNotNull(savedUser.getId());
        assertEquals(user1.getUsername(), savedUser.getUsername());
        assertEquals(user1.getEmail(), savedUser.getEmail());
        assertEquals(user1.getName(), savedUser.getName());
        assertEquals(user1.getPhone(), savedUser.getPhone());
    }

    @Test
    @DisplayName("测试通过ID查找用户")
    void testFindById() {
        User savedUser = entityManager.persistAndFlush(user1);

        Optional<User> foundUser = userRepository.findById(savedUser.getId());

        assertTrue(foundUser.isPresent());
        assertEquals(savedUser.getUsername(), foundUser.get().getUsername());
        assertEquals(savedUser.getEmail(), foundUser.get().getEmail());
    }

    @Test
    @DisplayName("测试通过用户名查找用户")
    void testFindByUsername() {
        entityManager.persistAndFlush(user1);

        Optional<User> foundUser = userRepository.findByUsername("testuser1");

        assertTrue(foundUser.isPresent());
        assertEquals("testuser1", foundUser.get().getUsername());
        assertEquals("test1@example.com", foundUser.get().getEmail());
    }

    @Test
    @DisplayName("测试通过邮箱查找用户")
    void testFindByEmail() {
        entityManager.persistAndFlush(user1);

        Optional<User> foundUser = userRepository.findByEmail("test1@example.com");

        assertTrue(foundUser.isPresent());
        assertEquals("test1@example.com", foundUser.get().getEmail());
        assertEquals("testuser1", foundUser.get().getUsername());
    }

    @Test
    @DisplayName("测试通过状态查找用户")
    void testFindByStatus() {
        user1.setStatus(User.UserStatus.ACTIVE);
        user2.setStatus(User.UserStatus.INACTIVE);
        entityManager.persistAndFlush(user1);
        entityManager.persistAndFlush(user2);

        List<User> activeUsers = userRepository.findByStatus(User.UserStatus.ACTIVE);
        List<User> inactiveUsers = userRepository.findByStatus(User.UserStatus.INACTIVE);

        assertEquals(1, activeUsers.size());
        assertEquals(1, inactiveUsers.size());
        assertEquals("testuser1", activeUsers.get(0).getUsername());
        assertEquals("testuser2", inactiveUsers.get(0).getUsername());
    }

    @Test
    @DisplayName("测试检查用户名是否存在")
    void testExistsByUsername() {
        entityManager.persistAndFlush(user1);

        boolean exists = userRepository.existsByUsername("testuser1");
        boolean notExists = userRepository.existsByUsername("nonexistent");

        assertTrue(exists);
        assertFalse(notExists);
    }

    @Test
    @DisplayName("测试检查邮箱是否存在")
    void testExistsByEmail() {
        entityManager.persistAndFlush(user1);

        boolean exists = userRepository.existsByEmail("test1@example.com");
        boolean notExists = userRepository.existsByEmail("nonexistent@example.com");

        assertTrue(exists);
        assertFalse(notExists);
    }

    @Test
    @DisplayName("测试通过名称包含关键词查找用户")
    void testFindByNameContainingIgnoreCase() {
        entityManager.persistAndFlush(user1);
        entityManager.persistAndFlush(user2);

        List<User> users = userRepository.findByNameContainingIgnoreCase("User");

        assertEquals(2, users.size());
        assertTrue(users.stream().anyMatch(u -> u.getName().contains("User")));
    }

    @Test
    @DisplayName("测试删除用户")
    void testDeleteUser() {
        User savedUser = entityManager.persistAndFlush(user1);
        Long userId = savedUser.getId();

        userRepository.deleteById(userId);

        Optional<User> deletedUser = userRepository.findById(userId);
        assertFalse(deletedUser.isPresent());
    }

    @Test
    @DisplayName("测试更新用户")
    void testUpdateUser() {
        User savedUser = entityManager.persistAndFlush(user1);

        savedUser.setName("Updated Name");
        savedUser.setEmail("updated@example.com");
        User updatedUser = userRepository.save(savedUser);

        assertEquals("Updated Name", updatedUser.getName());
        assertEquals("updated@example.com", updatedUser.getEmail());
    }
}