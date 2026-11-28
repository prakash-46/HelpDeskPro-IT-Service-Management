package com.helpdesk.dao;

import com.helpdesk.config.DatabaseConnection;
import com.helpdesk.util.PasswordUtil;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseConnectionTest {

    @Test
    void shouldConnectToHelpDeskProAndReadSeededRoles() throws Exception {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM roles");
             ResultSet rs = ps.executeQuery()) {

            assertNotNull(conn, "JDBC Connection should not be null");
            assertFalse(conn.isClosed(), "JDBC Connection should be open");
            assertTrue(rs.next(), "Query should return a row");
            assertEquals(3, rs.getInt(1), "Expected 3 seeded roles (ADMIN, TECHNICIAN, EMPLOYEE)");
        }
    }

    @Test
    void shouldHashAndVerifyPasswordsWithBCrypt() {
        String hash = PasswordUtil.hashPassword("Admin@123");
        assertTrue(hash.startsWith("$2a$"), "Hash should use BCrypt format");
        assertTrue(PasswordUtil.verifyPassword("Admin@123", hash));
        assertFalse(PasswordUtil.verifyPassword("WrongPassword", hash));
    }
}