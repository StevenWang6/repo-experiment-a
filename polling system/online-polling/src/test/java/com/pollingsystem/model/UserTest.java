package com.pollingsystem.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("User Model Tests")
class UserTest {

    @Test
    @DisplayName("Should create user with valid data")
    void shouldCreateUserWithValidData() {
        User user = new User("user123", "john_doe", "john@example.com");
        
        assertEquals("user123", user.getUserId());
        assertEquals("john_doe", user.getUsername());
        assertEquals("john@example.com", user.getEmail());
    }

    @Test
    @DisplayName("Should throw exception when userId is null")
    void shouldThrowExceptionWhenUserIdIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            new User(null, "john_doe", "john@example.com");
        });
    }

    @Test
    @DisplayName("Should throw exception when userId is empty")
    void shouldThrowExceptionWhenUserIdIsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> {
            new User("", "john_doe", "john@example.com");
        });
    }

    @Test
    @DisplayName("Should throw exception when username is null")
    void shouldThrowExceptionWhenUsernameIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            new User("user123", null, "john@example.com");
        });
    }

    @Test
    @DisplayName("Should throw exception when username is empty")
    void shouldThrowExceptionWhenUsernameIsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> {
            new User("user123", "", "john@example.com");
        });
    }

    @Test
    @DisplayName("Should allow email to be null")
    void shouldAllowEmailToBeNull() {
        User user = new User("user123", "john_doe", null);
        assertNull(user.getEmail());
    }

    @Test
    @DisplayName("Should consider users equal when userId is same")
    void shouldConsiderUsersEqualWhenUserIdIsSame() {
        User user1 = new User("user123", "john_doe", "john@example.com");
        User user2 = new User("user123", "jane_doe", "jane@example.com");
        
        assertEquals(user1, user2);
        assertEquals(user1.hashCode(), user2.hashCode());
    }

    @Test
    @DisplayName("Should consider users different when userId is different")
    void shouldConsiderUsersDifferentWhenUserIdIsDifferent() {
        User user1 = new User("user123", "john_doe", "john@example.com");
        User user2 = new User("user456", "john_doe", "john@example.com");
        
        assertNotEquals(user1, user2);
        assertNotEquals(user1.hashCode(), user2.hashCode());
    }

    @Test
    @DisplayName("Should return proper toString")
    void shouldReturnProperToString() {
        User user = new User("user123", "john_doe", "john@example.com");
        String toString = user.toString();
        
        assertTrue(toString.contains("user123"));
        assertTrue(toString.contains("john_doe"));
        assertTrue(toString.contains("john@example.com"));
    }
}