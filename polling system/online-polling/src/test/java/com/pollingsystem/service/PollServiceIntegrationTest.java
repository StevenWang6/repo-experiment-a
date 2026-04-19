package com.pollingsystem.service;

import com.pollingsystem.model.*;
import com.pollingsystem.repository.InMemoryPollRepository;
import org.junit.jupiter.api.*;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PollService Integration Tests")
class PollServiceIntegrationTest {

    private PollService pollService;
    private InMemoryPollRepository pollRepository;

    @BeforeEach
    void setUp() {
        pollRepository = new InMemoryPollRepository();
        pollService = new PollService(pollRepository);
    }

    @Test
    @DisplayName("Should create a new poll successfully")
    void shouldCreateANewPollSuccessfully() {
        List<String> options = Arrays.asList("Option A", "Option B", "Option C");
        LocalDateTime endAt = LocalDateTime.now().plusDays(7);
        
        Poll poll = pollService.createPoll("Test Poll", "Description", options, "user123", endAt);
        
        assertNotNull(poll);
        assertNotNull(poll.getPollId());
        assertEquals("Test Poll", poll.getTitle());
        assertEquals(3, poll.getOptions().size());
        assertTrue(pollRepository.existsById(poll.getPollId()));
    }

    @Test
    @DisplayName("Should retrieve a poll by ID")
    void shouldRetrieveAPollById() {
        List<String> options = Arrays.asList("Option A", "Option B");
        Poll createdPoll = pollService.createPoll("Test Poll", "Description", options, "user123", null);
        
        Poll retrievedPoll = pollService.getPoll(createdPoll.getPollId());
        
        assertNotNull(retrievedPoll);
        assertEquals(createdPoll.getPollId(), retrievedPoll.getPollId());
        assertEquals("Test Poll", retrievedPoll.getTitle());
    }

    @Test
    @DisplayName("Should return null when poll ID does not exist")
    void shouldReturnNullWhenPollIdDoesNotExist() {
        Poll poll = pollService.getPoll("nonexistent");
        assertNull(poll);
    }

    @Test
    @DisplayName("Should cast a vote successfully")
    void shouldCastAVoteSuccessfully() {
        List<String> options = Arrays.asList("Option A", "Option B");
        Poll poll = pollService.createPoll("Test Poll", "Description", options, "user123", null);
        
        Vote vote = pollService.castVote(poll.getPollId(), "user456", "Option A");
        
        assertNotNull(vote);
        assertEquals(poll.getPollId(), vote.getPollId());
        assertEquals("user456", vote.getUserId());
        assertEquals("Option A", vote.getOption());
        assertTrue(pollService.hasUserVoted(poll.getPollId(), "user456"));
    }

    @Test
    @DisplayName("Should not allow duplicate votes from same user")
    void shouldNotAllowDuplicateVotesFromSameUser() {
        List<String> options = Arrays.asList("Option A", "Option B");
        Poll poll = pollService.createPoll("Test Poll", "Description", options, "user123", null);
        
        pollService.castVote(poll.getPollId(), "user456", "Option A");
        
        assertThrows(IllegalStateException.class, () -> {
            pollService.castVote(poll.getPollId(), "user456", "Option B");
        });
    }

    @Test
    @DisplayName("Should not allow vote when poll is inactive")
    void shouldNotAllowVoteWhenPollIsInactive() {
        List<String> options = Arrays.asList("Option A", "Option B");
        LocalDateTime pastDate = LocalDateTime.now().minusDays(1);
        
        Poll poll = pollService.createPoll("Test Poll", "Description", options, "user123", pastDate);
        
        assertThrows(IllegalStateException.class, () -> {
            pollService.castVote(poll.getPollId(), "user456", "Option A");
        });
    }

    @Test
    @DisplayName("Should close a poll successfully")
    void shouldCloseAPollSuccessfully() {
        List<String> options = Arrays.asList("Option A", "Option B");
        Poll poll = pollService.createPoll("Test Poll", "Description", options, "user123", null);
        
        assertTrue(poll.isActive());
        
        pollService.closePoll(poll.getPollId(), "user123");
        
        Poll closedPoll = pollService.getPoll(poll.getPollId());
        assertFalse(closedPoll.isActive());
    }

    @Test
    @DisplayName("Should not allow non-creator to close poll")
    void shouldNotAllowNonCreatorToClosePoll() {
        List<String> options = Arrays.asList("Option A", "Option B");
        Poll poll = pollService.createPoll("Test Poll", "Description", options, "user123", null);
        
        assertThrows(SecurityException.class, () -> {
            pollService.closePoll(poll.getPollId(), "user999");
        });
    }

    @Test
    @DisplayName("Should calculate poll results correctly")
    void shouldCalculatePollResultsCorrectly() {
        List<String> options = Arrays.asList("Option A", "Option B", "Option C");
        Poll poll = pollService.createPoll("Test Poll", "Description", options, "user123", null);
        
        pollService.castVote(poll.getPollId(), "user456", "Option A");
        pollService.castVote(poll.getPollId(), "user789", "Option B");
        pollService.castVote(poll.getPollId(), "user999", "Option A");
        pollService.castVote(poll.getPollId(), "user111", "Option C");
        
        PollResult result = pollService.getPollResults(poll.getPollId());
        
        assertNotNull(result);
        assertEquals(poll.getPollId(), result.getPollId());
        assertEquals(4, result.getTotalVotes());
        assertEquals(2, result.getVotesForOption("Option A"));
        assertEquals(1, result.getVotesForOption("Option B"));
        assertEquals(1, result.getVotesForOption("Option C"));
        assertEquals(50.0, result.getPercentageForOption("Option A"), 0.01);
        assertEquals("Option A", result.getWinningOption());
    }

    @Test
    @DisplayName("Should delete poll successfully")
    void shouldDeletePollSuccessfully() {
        List<String> options = Arrays.asList("Option A", "Option B");
        Poll poll = pollService.createPoll("Test Poll", "Description", options, "user123", null);
        String pollId = poll.getPollId();
        
        assertNotNull(pollService.getPoll(pollId));
        
        pollService.deletePoll(pollId, "user123");
        
        assertNull(pollService.getPoll(pollId));
    }

    @Test
    @DisplayName("Should not allow non-creator to delete poll")
    void shouldNotAllowNonCreatorToDeletePoll() {
        List<String> options = Arrays.asList("Option A", "Option B");
        Poll poll = pollService.createPoll("Test Poll", "Description", options, "user123", null);
        
        assertThrows(SecurityException.class, () -> {
            pollService.deletePoll(poll.getPollId(), "user999");
        });
        
        // Verify poll still exists
        assertNotNull(pollService.getPoll(poll.getPollId()));
    }

    @Test
    @DisplayName("Should get all active polls")
    void shouldGetAllActivePolls() {
        List<String> options = Arrays.asList("Option A", "Option B");
        
        // Create active polls
        pollService.createPoll("Active Poll 1", "Description", options, "user123", null);
        pollService.createPoll("Active Poll 2", "Description", options, "user456", null);
        
        // Create inactive poll (ended)
        LocalDateTime pastDate = LocalDateTime.now().minusDays(1);
        pollService.createPoll("Inactive Poll", "Description", options, "user123", pastDate);
        
        List<Poll> activePolls = pollService.getAllActivePolls();
        
        assertEquals(2, activePolls.size());
        assertTrue(activePolls.stream().allMatch(Poll::isActive));
    }

    @Test
    @DisplayName("Should get polls by user ID")
    void shouldGetPollsByUserId() {
        List<String> options = Arrays.asList("Option A", "Option B");
        
        pollService.createPoll("User 123 Poll 1", "Description", options, "user123", null);
        pollService.createPoll("User 123 Poll 2", "Description", options, "user123", null);
        pollService.createPoll("User 456 Poll", "Description", options, "user456", null);
        
        List<Poll> user123Polls = pollService.getPollsByUser("user123");
        
        assertEquals(2, user123Polls.size());
        assertTrue(user123Polls.stream().allMatch(poll -> "user123".equals(poll.getCreatorUserId())));
    }

    @Test
    @DisplayName("Should return empty list for null user ID")
    void shouldReturnEmptyListForNullUserId() {
        List<Poll> polls = pollService.getPollsByUser(null);
        assertEquals(0, polls.size());
    }

    @Test
    @DisplayName("Should handle concurrent votes")
    void shouldHandleConcurrentVotes() throws InterruptedException {
        List<String> options = Arrays.asList("Option A", "Option B");
        Poll poll = pollService.createPoll("Concurrent Test", "Description", options, "user123", null);
        
        // Create multiple threads to simulate concurrent voting
        Runnable voteTask = () -> {
            try {
                String userId = "user" + Thread.currentThread().getName();
                pollService.castVote(poll.getPollId(), userId, "Option A");
            } catch (Exception e) {
                // Expected for duplicate votes in case of race condition
            }
        };
        
        Thread[] threads = new Thread[10];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(voteTask, "Thread-" + i);
            threads[i].start();
        }
        
        for (Thread thread : threads) {
            thread.join();
        }
        
        PollResult result = pollService.getPollResults(poll.getPollId());
        assertTrue(result.getTotalVotes() > 0);
        assertEquals("Option A", result.getWinningOption());
    }
}