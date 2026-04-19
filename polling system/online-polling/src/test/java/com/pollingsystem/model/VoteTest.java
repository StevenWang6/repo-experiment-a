package com.pollingsystem.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Vote Model Tests")
class VoteTest {

    @Test
    @DisplayName("Should create vote with valid data")
    void shouldCreateVoteWithValidData() {
        Vote vote = new Vote("poll123", "user123", "Option A");
        
        assertEquals("poll123", vote.getPollId());
        assertEquals("user123", vote.getUserId());
        assertEquals("Option A", vote.getOption());
        assertNotNull(vote.getTimestamp());
    }

    @Test
    @DisplayName("Should throw exception when pollId is null")
    void shouldThrowExceptionWhenPollIdIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Vote(null, "user123", "Option A");
        });
    }

    @Test
    @DisplayName("Should throw exception when pollId is empty")
    void shouldThrowExceptionWhenPollIdIsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Vote("", "user123", "Option A");
        });
    }

    @Test
    @DisplayName("Should throw exception when userId is null")
    void shouldThrowExceptionWhenUserIdIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Vote("poll123", null, "Option A");
        });
    }

    @Test
    @DisplayName("Should throw exception when userId is empty")
    void shouldThrowExceptionWhenUserIdIsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Vote("poll123", "", "Option A");
        });
    }

    @Test
    @DisplayName("Should throw exception when option is null")
    void shouldThrowExceptionWhenOptionIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Vote("poll123", "user123", null);
        });
    }

    @Test
    @DisplayName("Should throw exception when option is empty")
    void shouldThrowExceptionWhenOptionIsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Vote("poll123", "user123", "");
        });
    }

    @Test
    @DisplayName("Should set timestamp automatically")
    void shouldSetTimestampAutomatically() {
        Vote vote = new Vote("poll123", "user123", "Option A");
        assertNotNull(vote.getTimestamp());
    }

    @Test
    @DisplayName("Should consider votes equal when pollId and userId are same")
    void shouldConsiderVotesEqualWhenPollIdAndUserIdAreSame() {
        Vote vote1 = new Vote("poll123", "user123", "Option A");
        Vote vote2 = new Vote("poll123", "user123", "Option B");
        
        assertEquals(vote1, vote2);
        assertEquals(vote1.hashCode(), vote2.hashCode());
    }

    @Test
    @DisplayName("Should consider votes different when pollId is different")
    void shouldConsiderVotesDifferentWhenPollIdIsDifferent() {
        Vote vote1 = new Vote("poll123", "user123", "Option A");
        Vote vote2 = new Vote("poll456", "user123", "Option A");
        
        assertNotEquals(vote1, vote2);
    }

    @Test
    @DisplayName("Should consider votes different when userId is different")
    void shouldConsiderVotesDifferentWhenUserIdIsDifferent() {
        Vote vote1 = new Vote("poll123", "user123", "Option A");
        Vote vote2 = new Vote("poll123", "user456", "Option A");
        
        assertNotEquals(vote1, vote2);
    }

    @Test
    @DisplayName("Should return proper toString")
    void shouldReturnProperToString() {
        Vote vote = new Vote("poll123", "user123", "Option A");
        String toString = vote.toString();
        
        assertTrue(toString.contains("poll123"));
        assertTrue(toString.contains("user123"));
        assertTrue(toString.contains("Option A"));
    }
}