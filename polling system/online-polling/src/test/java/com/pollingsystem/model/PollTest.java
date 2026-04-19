package com.pollingsystem.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Poll Model Tests")
class PollTest {

    @Test
    @DisplayName("Should create poll with valid data")
    void shouldCreatePollWithValidData() {
        List<String> options = Arrays.asList("Option A", "Option B", "Option C");
        LocalDateTime endAt = LocalDateTime.now().plusDays(7);
        
        Poll poll = new Poll("Test Poll", "Test Description", options, "user123", endAt);
        
        assertNotNull(poll.getPollId());
        assertEquals("Test Poll", poll.getTitle());
        assertEquals("Test Description", poll.getDescription());
        assertEquals(3, poll.getOptions().size());
        assertEquals("user123", poll.getCreatorUserId());
        assertTrue(poll.isActive());
    }

    @Test
    @DisplayName("Should throw exception when title is null")
    void shouldThrowExceptionWhenTitleIsNull() {
        List<String> options = Arrays.asList("Option A", "Option B");
        assertThrows(IllegalArgumentException.class, () -> {
            new Poll(null, "Description", options, "user123", null);
        });
    }

    @Test
    @DisplayName("Should throw exception when title is empty")
    void shouldThrowExceptionWhenTitleIsEmpty() {
        List<String> options = Arrays.asList("Option A", "Option B");
        assertThrows(IllegalArgumentException.class, () -> {
            new Poll("", "Description", options, "user123", null);
        });
    }

    @Test
    @DisplayName("Should throw exception when options is null")
    void shouldThrowExceptionWhenOptionsIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Poll("Title", "Description", null, "user123", null);
        });
    }

    @Test
    @DisplayName("Should throw exception when options has less than 2 items")
    void shouldThrowExceptionWhenOptionsHasLessThan2Items() {
        List<String> singleOption = Arrays.asList("Option A");
        assertThrows(IllegalArgumentException.class, () -> {
            new Poll("Title", "Description", singleOption, "user123", null);
        });
    }

    @Test
    @DisplayName("Should throw exception when creatorUserId is null")
    void shouldThrowExceptionWhenCreatorUserIdIsNull() {
        List<String> options = Arrays.asList("Option A", "Option B");
        assertThrows(IllegalArgumentException.class, () -> {
            new Poll("Title", "Description", options, null, null);
        });
    }

    @Test
    @DisplayName("Should throw exception when creatorUserId is empty")
    void shouldThrowExceptionWhenCreatorUserIdIsEmpty() {
        List<String> options = Arrays.asList("Option A", "Option B");
        assertThrows(IllegalArgumentException.class, () -> {
            new Poll("Title", "Description", options, "", null);
        });
    }

    @Test
    @DisplayName("Should generate unique poll ID")
    void shouldGenerateUniquePollId() {
        List<String> options = Arrays.asList("Option A", "Option B");
        
        Poll poll1 = new Poll("Title 1", "Description", options, "user123", null);
        Poll poll2 = new Poll("Title 2", "Description", options, "user123", null);
        
        assertNotEquals(poll1.getPollId(), poll2.getPollId());
    }

    @Test
    @DisplayName("Should be active when endAt is null")
    void shouldBeActiveWhenEndAtIsNull() {
        List<String> options = Arrays.asList("Option A", "Option B");
        
        Poll poll = new Poll("Title", "Description", options, "user123", null);
        
        assertTrue(poll.isActive());
    }

    @Test
    @DisplayName("Should be active when endAt is in the future")
    void shouldBeActiveWhenEndAtIsInTheFuture() {
        List<String> options = Arrays.asList("Option A", "Option B");
        LocalDateTime futureDate = LocalDateTime.now().plusDays(7);
        
        Poll poll = new Poll("Title", "Description", options, "user123", futureDate);
        
        assertTrue(poll.isActive());
    }

    @Test
    @DisplayName("Should not be active when endAt is in the past")
    void shouldNotBeActiveWhenEndAtIsInThePast() {
        List<String> options = Arrays.asList("Option A", "Option B");
        LocalDateTime pastDate = LocalDateTime.now().minusDays(1);
        
        Poll poll = new Poll("Title", "Description", options, "user123", pastDate);
        
        assertFalse(poll.isActive());
    }

    @Test
    @DisplayName("Should detect if user has voted")
    void shouldDetectIfUserHasVoted() {
        List<String> options = Arrays.asList("Option A", "Option B");
        Poll poll = new Poll("Title", "Description", options, "user123", null);
        
        assertFalse(poll.hasUserVoted("user456"));
        
        poll.addVote("user456", "Option A");
        assertTrue(poll.hasUserVoted("user456"));
    }

    @Test
    @DisplayName("Should throw exception when adding vote with null userId")
    void shouldThrowExceptionWhenAddingVoteWithNullUserId() {
        List<String> options = Arrays.asList("Option A", "Option B");
        Poll poll = new Poll("Title", "Description", options, "user123", null);
        
        assertThrows(IllegalArgumentException.class, () -> {
            poll.addVote(null, "Option A");
        });
    }

    @Test
    @DisplayName("Should throw exception when adding vote with null option")
    void shouldThrowExceptionWhenAddingVoteWithNullOption() {
        List<String> options = Arrays.asList("Option A", "Option B");
        Poll poll = new Poll("Title", "Description", options, "user123", null);
        
        assertThrows(IllegalArgumentException.class, () -> {
            poll.addVote("user456", null);
        });
    }

    @Test
    @DisplayName("Should throw exception when adding vote with invalid option")
    void shouldThrowExceptionWhenAddingVoteWithInvalidOption() {
        List<String> options = Arrays.asList("Option A", "Option B");
        Poll poll = new Poll("Title", "Description", options, "user123", null);
        
        assertThrows(IllegalArgumentException.class, () -> {
            poll.addVote("user456", "Invalid Option");
        });
    }

    @Test
    @DisplayName("Should throw exception when adding vote to inactive poll")
    void shouldThrowExceptionWhenAddingVoteToInactivePoll() {
        List<String> options = Arrays.asList("Option A", "Option B");
        LocalDateTime pastDate = LocalDateTime.now().minusDays(1);
        
        Poll poll = new Poll("Title", "Description", options, "user123", pastDate);
        assertFalse(poll.isActive());
        
        assertThrows(IllegalStateException.class, () -> {
            poll.addVote("user456", "Option A");
        });
    }

    @Test
    @DisplayName("Should throw exception when user votes twice in same poll")
    void shouldThrowExceptionWhenUserVotesTwiceInSamePoll() {
        List<String> options = Arrays.asList("Option A", "Option B");
        Poll poll = new Poll("Title", "Description", options, "user123", null);
        
        poll.addVote("user456", "Option A");
        
        assertThrows(IllegalStateException.class, () -> {
            poll.addVote("user456", "Option B");
        });
    }

    @Test
    @DisplayName("Should successfully add vote")
    void shouldSuccessfullyAddVote() {
        List<String> options = Arrays.asList("Option A", "Option B", "Option C");
        Poll poll = new Poll("Title", "Description", options, "user123", null);
        
        poll.addVote("user456", "Option A");
        
        assertTrue(poll.hasUserVoted("user456"));
        assertEquals(1, poll.getVotedUserIds().size());
        assertTrue(poll.getVotedUserIds().contains("user456"));
    }

    @Test
    @DisplayName("Should return empty set when no votes")
    void shouldReturnEmptySetWhenNoVotes() {
        List<String> options = Arrays.asList("Option A", "Option B");
        Poll poll = new Poll("Title", "Description", options, "user123", null);
        
        assertEquals(0, poll.getVotedUserIds().size());
    }

    @Test
    @DisplayName("Should handle null userId when checking if user voted")
    void shouldHandleNullUserIdWhenCheckingIfUserVoted() {
        List<String> options = Arrays.asList("Option A", "Option B");
        Poll poll = new Poll("Title", "Description", options, "user123", null);
        
        assertFalse(poll.hasUserVoted(null));
    }

    @Test
    @DisplayName("Should deactivate poll")
    void shouldDeactivatePoll() {
        List<String> options = Arrays.asList("Option A", "Option B");
        Poll poll = new Poll("Title", "Description", options, "user123", null);
        
        assertTrue(poll.isActive());
        poll.deactivate();
        assertFalse(poll.isActive());
    }

    @Test
    @DisplayName("Should properly handle toString")
    void shouldProperlyHandleToString() {
        List<String> options = Arrays.asList("Option A", "Option B");
        Poll poll = new Poll("Title", "Description", options, "user123", null);
        
        String toString = poll.toString();
        assertTrue(toString.contains(poll.getPollId()));
        assertTrue(toString.contains("Title"));
        assertTrue(toString.contains("Option A"));
        assertTrue(toString.contains("user123"));
    }
}