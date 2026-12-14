package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("AuthService - Unit test (JUnit 5)")
class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @Test
    @DisplayName("TC_JU_01: Đăng nhập admin hợp lệ trả về User có role ADMIN")
    void tcJu01_loginValidAdmin() {
        User user = authService.login("admin", "Admin123");
        assertNotNull(user);
        assertEquals("admin", user.getUsername());
        assertEquals("ADMIN", user.getRole());
    }

    @ParameterizedTest(name = "TC_JU_02: sai thông tin [{0} / {1}] -> null")
    @CsvSource({"admin,WrongPass1", "unknown,Admin123", "admin,admin123"})
    void tcJu02_loginWrongCredentialsReturnsNull(String username, String password) {
        assertNull(authService.login(username, password));
    }

    @Test
    @DisplayName("TC_JU_03: Tài khoản bị khóa ném IllegalStateException")
    void tcJu03_lockedAccountThrows() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> authService.login("locked", "Locked123"));
        assertEquals("Tài khoản đã bị khóa", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_04: Username/password null hoặc rỗng trả về null")
    void tcJu04_nullOrBlankInputReturnsNull() {
        assertNull(authService.login(null, "Admin123"));
        assertNull(authService.login("admin", null));
        assertNull(authService.login("   ", "Admin123"));
        assertNull(authService.login("admin", ""));
    }

    @ParameterizedTest(name = "TC_JU_05: mật khẩu hợp lệ [{0}]")
    @ValueSource(strings = {"Abc123", "abcdef1", "123abc"})
    void tcJu05_validPasswords(String password) {
        assertTrue(authService.isValidPassword(password));
    }

    @ParameterizedTest(name = "TC_JU_05: mật khẩu không hợp lệ [{0}]")
    @ValueSource(strings = {"Abc12", "abcdef", "123456", "abc 123", "ab c12"})
    void tcJu05_invalidPasswords(String password) {
        assertFalse(authService.isValidPassword(password));
    }

    @Test
    @DisplayName("TC_JU_06: Biên độ dài mật khẩu (32 hợp lệ, 33 không hợp lệ, null không hợp lệ)")
    void tcJu06_passwordLengthBoundary() {
        assertTrue(authService.isValidPassword("a1" + "b".repeat(30)));   // 32 ký tự
        assertFalse(authService.isValidPassword("a1" + "b".repeat(31)));  // 33 ký tự
        assertFalse(authService.isValidPassword(null));
    }

    @Test
    @DisplayName("TC_JU_07: Đăng ký hợp lệ tạo User role USER, active = true")
    void tcJu07_registerValid() {
        User user = authService.register("newuser01", "newuser01@test.local", "Abc12345", "Abc12345");
        assertTrue(user.getId() > 0);
        assertEquals("USER", user.getRole());
        assertTrue(user.isActive());
        assertNotNull(DataStore.getInstance().findUserByUsername("newuser01"));
    }

    @ParameterizedTest(name = "TC_JU_08: username không hợp lệ [{0}]")
    @ValueSource(strings = {"ab", "bad-name", "has space", "toolongusername_1234567"})
    void tcJu08_invalidUsernameRejected(String username) {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register(username, "valid@test.local", "Abc12345", "Abc12345"));
    }

    @Test
    @DisplayName("TC_JU_09: Username trùng (không phân biệt hoa/thường) bị từ chối")
    void tcJu09_duplicateUsernameIgnoreCase() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> authService.register("ADMIN", "fresh@test.local", "Abc12345", "Abc12345"));
        assertEquals("Tên đăng nhập đã tồn tại", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_10: Email trùng (không phân biệt hoa/thường) bị từ chối")
    void tcJu10_duplicateEmailIgnoreCase() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> authService.register("freshuser1", "ADMIN@cinema.local", "Abc12345", "Abc12345"));
        assertEquals("Email đã được sử dụng", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_11: Xác nhận mật khẩu không khớp bị từ chối")
    void tcJu11_confirmPasswordMismatch() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> authService.register("freshuser2", "fresh2@test.local", "Abc12345", "Abc99999"));
        assertEquals("Xác nhận mật khẩu không khớp", ex.getMessage());
    }
}
