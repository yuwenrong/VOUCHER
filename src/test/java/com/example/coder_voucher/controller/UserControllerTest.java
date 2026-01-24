package com.example.coder_voucher.controller;

import com.example.coder_voucher.dto.ApiResponse;
import com.example.coder_voucher.entity.User;
import com.example.coder_voucher.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@DisplayName("UserController 测试")
class UserControllerTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserController userController;

    private User user;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        user = new User("testuser", "test@example.com", "Test User", "123456789");
        user.setId(1L);
    }

    @Test
    @DisplayName("测试获取所有用户")
    void testGetAllUsers() {
        List<User> users = Arrays.asList(user);
        when(userRepository.findAll()).thenReturn(users);

        ResponseEntity<ApiResponse<List<User>>> response = userController.getAllUsers();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Users retrieved successfully", response.getBody().getMessage());
        assertEquals(users, response.getBody().getData());
        verify(userRepository).findAll();
    }

    @Test
    @DisplayName("测试按用户名获取用户 - 用户存在")
    void testGetUserByUsername_UserExists() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

        ResponseEntity<ApiResponse<User>> response = userController.getUserByUsername("testuser");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("User retrieved successfully", response.getBody().getMessage());
        assertEquals(user, response.getBody().getData());
        verify(userRepository).findByUsername("testuser");
    }

    @Test
    @DisplayName("测试按用户名获取用户 - 用户不存在")
    void testGetUserByUsername_UserNotFound() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        ResponseEntity<ApiResponse<User>> response = userController.getUserByUsername("nonexistent");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals("User not found with username: nonexistent", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        verify(userRepository).findByUsername("nonexistent");
    }

    @Test
    @DisplayName("测试创建用户 - 成功")
    void testCreateUser_Success() {
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(user);

        User newUser = new User("newuser", "new@example.com", "New User");
        ResponseEntity<ApiResponse<User>> response = userController.createUser(newUser);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("User created successfully", response.getBody().getMessage());
        assertEquals(user, response.getBody().getData());
        verify(userRepository).existsByUsername("newuser");
        verify(userRepository).existsByEmail("new@example.com");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("测试创建用户 - 用户名已存在")
    void testCreateUser_UsernameExists() {
        when(userRepository.existsByUsername("existinguser")).thenReturn(true);

        User newUser = new User("existinguser", "new@example.com", "New User");
        ResponseEntity<ApiResponse<User>> response = userController.createUser(newUser);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals("Username already exists: existinguser", response.getBody().getMessage());
        verify(userRepository).existsByUsername("existinguser");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("测试创建用户 - 邮箱已存在")
    void testCreateUser_EmailExists() {
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        User newUser = new User("newuser", "existing@example.com", "New User");
        ResponseEntity<ApiResponse<User>> response = userController.createUser(newUser);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals("Email already exists: existing@example.com", response.getBody().getMessage());
        verify(userRepository).existsByUsername("newuser");
        verify(userRepository).existsByEmail("existing@example.com");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("测试更新用户 - 成功")
    void testUpdateUser_Success() {
        User updatedUser = new User("testuser", "updated@example.com", "Updated User");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(updatedUser);

        ResponseEntity<ApiResponse<User>> response = userController.updateUser(1L, updatedUser);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("User updated successfully", response.getBody().getMessage());
        assertEquals(updatedUser, response.getBody().getData());
        verify(userRepository).findById(1L);
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("测试更新用户 - 用户不存在")
    void testUpdateUser_UserNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        ResponseEntity<ApiResponse<User>> response = userController.updateUser(999L, user);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals("User not found with id: 999", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        verify(userRepository).findById(999L);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("测试删除用户 - 成功")
    void testDeleteUser_Success() {
        when(userRepository.existsById(1L)).thenReturn(true);

        ResponseEntity<ApiResponse<Void>> response = userController.deleteUser(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("User deleted successfully", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        verify(userRepository).existsById(1L);
        verify(userRepository).deleteById(1L);
    }

    @Test
    @DisplayName("测试删除用户 - 用户不存在")
    void testDeleteUser_UserNotFound() {
        when(userRepository.existsById(999L)).thenReturn(false);

        ResponseEntity<ApiResponse<Void>> response = userController.deleteUser(999L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
        assertEquals("User not found with id: 999", response.getBody().getMessage());
        assertNull(response.getBody().getData());
        verify(userRepository).existsById(999L);
        verify(userRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("验证控制器映射路径")
    void testControllerMapping() {
        // 验证类级别的请求映射
        assertEquals(true, userController.getClass().isAnnotationPresent(org.springframework.web.bind.annotation.RestController.class));
        assertEquals(true, userController.getClass().isAnnotationPresent(org.springframework.web.bind.annotation.RequestMapping.class));
        
        org.springframework.web.bind.annotation.RequestMapping mapping = 
            userController.getClass().getAnnotation(org.springframework.web.bind.annotation.RequestMapping.class);
        assertEquals("/api/users", mapping.value()[0]);
    }
}