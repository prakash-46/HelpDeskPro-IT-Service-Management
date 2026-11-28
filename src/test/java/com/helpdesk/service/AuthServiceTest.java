package com.helpdesk.service;

import com.helpdesk.dao.UserDAO;
import com.helpdesk.model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private static final String TEST_EMAIL = "junit.employee@helpdeskpro.com";
    private final AuthService authService = new AuthService();
    private final UserDAO userDAO = new UserDAO();

    @AfterEach
    void cleanUp() throws Exception {
        userDAO.deleteByEmail(TEST_EMAIL);
    }

    @Test
    void shouldRegisterAuthenticateAndRejectDuplicates() throws Exception {
        User created = authService.registerEmployee("Test Employee", TEST_EMAIL, "Secure@123", 1);
        assertTrue(created.getUserId() > 0);
        assertEquals("EMPLOYEE", created.getRoleName());
        assertNotEquals("Secure@123", created.getPasswordHash());

        assertThrows(IllegalArgumentException.class, () ->
                authService.registerEmployee("Duplicate User", TEST_EMAIL, "Secure@123", 1));

        Optional<User> validLogin = authService.authenticate(TEST_EMAIL, "Secure@123");
        assertTrue(validLogin.isPresent());
        assertEquals("Test Employee", validLogin.get().getFullName());

        Optional<User> invalidLogin = authService.authenticate(TEST_EMAIL, "WrongPass123");
        assertTrue(invalidLogin.isEmpty());
    }
}