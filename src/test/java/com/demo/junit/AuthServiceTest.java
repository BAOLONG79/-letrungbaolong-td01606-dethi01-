package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private DataStore dataStore;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        dataStore = DataStore.getInstance();
        authService = new AuthService(dataStore);
    }

    @Test
    void loginSuccessWithValidCredentials() {
        String username = "ju_login_ok_01";
        dataStore.saveUser(new User(0, username, "ju_login_ok_01@clinic.vn", "Admin123", "ADMIN", true));

        User loggedIn = authService.login("  " + username + "  ", "Admin123");

        assertNotNull(loggedIn);
        assertEquals(username, loggedIn.getUsername());
        assertTrue(loggedIn.isActive());
    }

    @Test
    void loginReturnsNullWhenBlankOrWrongPassword() {
        String username = "ju_login_chk_02";
        dataStore.saveUser(new User(0, username, "ju_login_chk_02@clinic.vn", "Admin123", "ADMIN", true));

        assertNull(authService.login("   ", "Admin123"));
        assertNull(authService.login(username, ""));
        assertNull(authService.login(username, "WrongPass1"));
        assertNull(authService.login("unknown_user_999", "Admin123"));
    }

    @Test
    void loginThrowsIllegalStateExceptionWhenAccountLocked() {
        String username = "ju_locked_03";
        dataStore.saveUser(new User(0, username, "ju_locked_03@clinic.vn", "Pass1234", "USER", false));

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> authService.login(username, "Pass1234"));
        assertEquals("Tài khoản đã bị khóa", ex.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Abc123",
            "Pass1234567890",
            "A1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6"
    })
    void isValidPasswordReturnsTrueForValidPasswords(String password) {
        assertTrue(authService.isValidPassword(password));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Ab12",
            "A1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p67",
            "Abc 123",
            "Abcdefgh",
            "12345678"
    })
    void isValidPasswordReturnsFalseForInvalidPasswords(String password) {
        assertFalse(authService.isValidPassword(password));
    }

    @Test
    void registerSuccessCreatesUserWithRoleUserAndActiveTrue() {
        String username = "ju_reg_ok_05";
        String email = "ju_reg_ok_05@clinic.vn";

        User created = authService.register("  " + username + "  ", "  " + email + "  ", "Pass1234", "Pass1234");

        assertNotNull(created);
        assertEquals(username, created.getUsername());
        assertEquals(email, created.getEmail());
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());
    }

    @Test
    void registerThrowsIllegalArgumentExceptionOnInvalidOrDuplicateData() {
        String dupUser = "ju_reg_dup_06";
        String dupEmail = "ju_reg_dup_06@clinic.vn";
        dataStore.saveUser(new User(0, dupUser, dupEmail, "Pass1234", "USER", true));

        assertThrows(IllegalArgumentException.class,
                () -> authService.register("ab", "ju_new_06a@clinic.vn", "Pass1234", "Pass1234"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.register(dupUser, "ju_new_06b@clinic.vn", "Pass1234", "Pass1234"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("ju_valid_06c", "invalid-email", "Pass1234", "Pass1234"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("ju_valid_06d", dupEmail, "Pass1234", "Pass1234"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("ju_valid_06e", "ju_new_06e@clinic.vn", "badpass", "badpass"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("ju_valid_06f", "ju_new_06f@clinic.vn", "Pass1234", "Pass9999"));
    }
}