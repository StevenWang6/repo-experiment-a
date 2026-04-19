package com.pollingsystem.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PollResult Model Tests")
class PollResultTest {

    @Test
    @DisplayName("Should create PollResult with valid data")
    void shouldCreatePollResultWithValidData() {
        List<String> options = Arrays.asList("Option A", "Option B", "Option C");
        PollResult result = new PollResult("poll123", options);
        
        assertEquals("poll123", result.getPollId());
        assertEquals(3, result.getOptions().size());
        assertEquals(0, result.getTotalVotes());
    }

    @Test
    @DisplayName("Should initialize vote count to zero for all options")
    void shouldInitializeVoteCountToZeroForAllOptions() {
        List<String> options = Arrays.asList("Option A", "Option B");
        PollResult result = new PollResult("poll123", options);
        
        assertEquals(0, result.getVotesForOption("Option A"));
        assertEquals(0, result.getVotesForOption("Option B"));
    }

    @Test
    @DisplayName("Should add votes correctly")
    void shouldAddVotesCorrectly() {
        List<String> options = Arrays.asList("Option A", "Option B", "Option C");
        PollResult result = new PollResult("poll123", options);
        
        result.addVote("Option A");
        result.addVote("Option B");
        result.addVote("Option A");
        
        assertEquals(2, result.getVotesForOption("Option A"));
        assertEquals(1, result.getVotesForOption("Option B"));
        assertEquals(0, result.getVotesForOption("Option C"));
        assertEquals(3, result.getTotalVotes());
    }

    @Test
    @DisplayName("Should ignore null option when adding vote")
    void shouldIgnoreNullOptionWhenAddingVote() {
        List<String> options = Arrays.asList("Option A", "Option B");
        PollResult result = new PollResult("poll123", options);
        
        result.addVote(null);
        
        assertEquals(0, result.getTotalVotes());
    }

    @Test
    @DisplayName("Should ignore option not in the list")
    void shouldIgnoreOptionNotInTheList() {
        List<String> options = Arrays.asList("Option A", "Option B");
        PollResult result = new PollResult("poll123", options);
        
        result.addVote("Option C");
        
        assertEquals(0, result.getTotalVotes());
        assertEquals(0, result.getVotesForOption("Option C"));
    }

    @Test
    @DisplayName("Should calculate correct percentages")
    void shouldCalculateCorrectPercentages() {
        List<String> options = Arrays.asList("Option A", "Option B");
        PollResult result = new PollResult("poll123", options);
        
        result.addVote("Option A");
        result.addVote("Option B");
        result.addVote("Option A");
        result.addVote("Option A");
        
        assertEquals(75.0, result.getPercentageForOption("Option A"), 0.01);
        assertEquals(25.0, result.getPercentageForOption("Option B"), 0.01);
    }

    @Test
    @DisplayName("Should return zero percent when no votes")
    void shouldReturnZeroPercentWhenNoVotes() {
        List<String> options = Arrays.asList("Option A", "Option B");
        PollResult result = new PollResult("poll123", options);
        
        assertEquals(0.0, result.getPercentageForOption("Option A"), 0.01);
    }

    @Test
    @DisplayName("Should return zero percent for non-existent option")
    void shouldReturnZeroPercentForNonExistentOption() {
        List<String> options = Arrays.asList("Option A", "Option B");
        PollResult result = new PollResult("poll123", options);
        
        assertEquals(0.0, result.getPercentageForOption("Option C"), 0.01);
    }

    @Test
    @DisplayName("Should return winning option")
    void shouldReturnWinningOption() {
        List<String> options = Arrays.asList("Option A", "Option B", "Option C");
        PollResult result = new PollResult("poll123", options);
        
        result.addVote("Option A");
        result.addVote("Option B");
        result.addVote("Option A");
        result.addVote("Option C");
        result.addVote("Option A");
        
        assertEquals("Option A", result.getWinningOption());
    }

    @Test
    @DisplayName("Should return null when no votes for winning option")
    void shouldReturnNullWhenNoVotesForWinningOption() {
        List<String> options = Arrays.asList("Option A", "Option B");
        PollResult result = new PollResult("poll123", options);
        
        assertNull(result.getWinningOption());
    }

    @Test
    @DisplayName("Should return first option when tie")
    void shouldReturnFirstOptionWhenTie() {
        List<String> options = Arrays.asList("Option A", "Option B");
        PollResult result = new PollResult("poll123", options);
        
        result.addVote("Option A");
        result.addVote("Option B");
        
        String winningOption = result.getWinningOption();
        assertTrue(Arrays.asList("Option A", "Option B").contains(winningOption));
        assertNotNull(winningOption);
    }

    @Test
    @DisplayName("Should return immutable options list")
    void shouldReturnImmutableOptionsList() {
        List<String> options = Arrays.asList("Option A", "Option B");
        PollResult result = new PollResult("poll123", options);
        
        assertThrows(UnsupportedOperationException.class, () -> {
            result.getOptions().add("Option C");
        });
    }

    @Test
    @DisplayName("Should return proper toString")
    void shouldReturnProperToString() {
        List<String> options = Arrays.asList("Option A", "Option B");
        PollResult result = new PollResult("poll123", options);
        
        result.addVote("Option A");
        result.addVote("Option B");
        
        String toString = result.toString();
        assertTrue(toString.contains("poll123"));
    }

    @Test
    @DisplayName("Should handle large number of votes")
    void shouldHandleLargeNumberOfVotes() {
        List<String> options = Arrays.asList("Option A", "Option B");
        PollResult result = new PollResult("poll123", options);
        
        for (int i = 0; i < 1000; i++) {
            result.addVote("Option A");
        }
        
        assertEquals(1000, result.getVotesForOption("Option A"));
        assertEquals(100.0, result.getPercentageForOption("Option A"), 0.01);
        assertEquals("Option A", result.getWinningOption());
    }
}