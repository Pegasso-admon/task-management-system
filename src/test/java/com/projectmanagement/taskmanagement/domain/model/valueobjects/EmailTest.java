package com.projectmanagement.taskmanagement.domain.model.valueobjects;

import com.projectmanagement.taskmanagement.domain.exception.BusinessRuleViolationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Email value object.
 * Tests validation and immutability.
 */
@DisplayName("Email Value Object Tests")
class EmailTest {

    @Test
    @DisplayName("Should create email with valid format")
    void shouldCreateEmailWithValidFormat() {
        Email email = Email.of("user@example.com");

        assertNotNull(email);
        assertEquals("user@example.com", email.getValue());
    }

    @Test
    @DisplayName("Should throw exception for invalid email format")
    void shouldThrowExceptionForInvalidEmailFormat() {
        assertThrows(IllegalArgumentException.class, () -> Email.of("invalid-email"));
        assertThrows(IllegalArgumentException.class, () -> Email.of("@example.com"));
        assertThrows(IllegalArgumentException.class, () -> Email.of("user@"));
        assertThrows(IllegalArgumentException.class, () -> Email.of(""));
    }

    @Test
    @DisplayName("Should throw exception for null email")
    void shouldThrowExceptionForNullEmail() {
        assertThrows(IllegalArgumentException.class, () -> Email.of(null));
    }

    @Test
    @DisplayName("Should be equal when values are same")
    void shouldBeEqualWhenValuesAreSame() {
        Email email1 = Email.of("user@example.com");
        Email email2 = Email.of("user@example.com");

        assertEquals(email1, email2);
        assertEquals(email1.hashCode(), email2.hashCode());
    }

    @Test
    @DisplayName("Should not be equal when values are different")
    void shouldNotBeEqualWhenValuesAreDifferent() {
        Email email1 = Email.of("user1@example.com");
        Email email2 = Email.of("user2@example.com");

        assertNotEquals(email1, email2);
    }
}
