package com.pollingsystem.repository;

import com.pollingsystem.model.Poll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("InMemoryPollRepository Tests")
class InMemoryPollRepositoryTest {

    private InMemoryPollRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryPollRepository();
    }

    @Test
    @DisplayName("Should save poll successfully")
    void shouldSavePollSuccessfully() {
        List<String> options = Arrays.asList("Option A", "Option B");
        Poll poll = new Poll("Test Poll", "Description", options, "user123", null);
        
        Poll saved = repository.save(poll);
        
        assertNotNull(saved);
        assertEquals(poll.getPollId(), saved.getPollId());
        assertTrue(repository.existsById(poll.getPollId()));
    }

    @Test
    @DisplayName("Should throw exception when saving null poll")
    void shouldThrowExceptionWhenSavingNullPoll() {
        assertThrows(IllegalArgumentException.class, () -> {
            repository.save(null);
        });
    }

    @Test
    @DisplayName("Should find poll by ID")
    void shouldFindPollById() {
        List<String> options = Arrays.asList("Option A", "Option B");
        Poll poll = new Poll("Test Poll", "Description", options, "user123", null);
        repository.save(poll);
        
        Poll found = repository.findById(poll.getPollId());
        
        assertNotNull(found);
        assertEquals(poll.getPollId(), found.getPollId());
        assertEquals("Test Poll", found.getTitle());
    }

    @Test
    @DisplayName("Should return null when poll ID does not exist")
    void shouldReturnNullWhenPollIdDoesNotExist() {
        Poll found = repository.findById("nonexistent");
        assertNull(found);
    }

    @Test
    @DisplayName("Should return null for null poll ID")
    void shouldReturnNullForNullPollId() {
        Poll found = repository.findById(null);
        assertNull(found);
    }

    @Test
    @DisplayName("Should find all polls")
    void shouldFindAllPolls() {
        List<String> options = Arrays.asList("Option A", "Option B");
        
        Poll poll1 = new Poll("Poll 1", "Description", options, "user123", null);
        Poll poll2 = new Poll("Poll 2", "Description", options, "user456", null);
        Poll poll3 = new Poll("Poll 3", "Description", options, "user789", null);
        
        repository.save(poll1);
        repository.save(poll2);
        repository.save(poll3);
        
        List<Poll> allPolls = repository.findAll();
        
        assertEquals(3, allPolls.size());
    }

    @Test
    @DisplayName("Should delete poll by ID")
    void shouldDeletePollById() {
        List<String> options = Arrays.asList("Option A", "Option B");
        Poll poll = new Poll("Test Poll", "Description", options, "user123", null);
        repository.save(poll);
        
        assertTrue(repository.existsById(poll.getPollId()));
        
        repository.deleteById(poll.getPollId());
        
        assertFalse(repository.existsById(poll.getPollId()));
        assertNull(repository.findById(poll.getPollId()));
    }

    @Test
    @DisplayName("Should not throw exception when deleting non-existent poll")
    void shouldNotThrowExceptionWhenDeletingNonExistentPoll() {
        assertDoesNotThrow(() -> {
            repository.deleteById("nonexistent");
        });
    }

    @Test
    @DisplayName("Should not throw exception when deleting with null ID")
    void shouldNotThrowExceptionWhenDeletingWithNullId() {
        assertDoesNotThrow(() -> {
            repository.deleteById(null);
        });
    }

    @Test
    @DisplayName("Should find polls by creator user ID")
    void shouldFindPollsByCreatorUserId() {
        List<String> options = Arrays.asList("Option A", "Option B");
        
        Poll poll1 = new Poll("Poll 1", "Description", options, "user123", null);
        Poll poll2 = new Poll("Poll 2", "Description", options, "user123", null);
        Poll poll3 = new Poll("Poll 3", "Description", options, "user456", null);
        
        repository.save(poll1);
        repository.save(poll2);
        repository.save(poll3);
        
        List<Poll> user123Polls = repository.findByCreatorUserId("user123");
        
        assertEquals(2, user123Polls.size());
        assertTrue(user123Polls.stream().allMatch(p -> "user123".equals(p.getCreatorUserId())));
    }

    @Test
    @DisplayName("Should return empty list for null creator user ID")
    void shouldReturnEmptyListForNullCreatorUserId() {
        List<Poll> polls = repository.findByCreatorUserId(null);
        assertEquals(0, polls.size());
    }

    @Test
    @DisplayName("Should return empty list for non-existent creator")
    void shouldReturnEmptyListForNonExistentCreator() {
        List<Poll> polls = repository.findByCreatorUserId("nonexistent");
        assertEquals(0, polls.size());
    }

    @Test
    @DisplayName("Should return true when poll exists")
    void shouldReturnTrueWhenPollExists() {
        List<String> options = Arrays.asList("Option A", "Option B");
        Poll poll = new Poll("Test Poll", "Description", options, "user123", null);
        repository.save(poll);
        
        assertTrue(repository.existsById(poll.getPollId()));
    }

    @Test
    @DisplayName("Should return false when poll does not exist")
    void shouldReturnFalseWhenPollDoesNotExist() {
        assertFalse(repository.existsById("nonexistent"));
    }

    @Test
    @DisplayName("Should return false for null poll ID")
    void shouldReturnFalseForNullPollId() {
        assertFalse(repository.existsById(null));
    }

    @Test
    @DisplayName("Should return correct count")
    void shouldReturnCorrectCount() {
        assertEquals(0, repository.count());
        
        List<String> options = Arrays.asList("Option A", "Option B");
        repository.save(new Poll("Poll 1", "Description", options, "user123", null));
        repository.save(new Poll("Poll 2", "Description", options, "user456", null));
        
        assertEquals(2, repository.count());
    }

    @Test
    @DisplayName("Should clear all polls")
    void shouldClearAllPolls() {
        List<String> options = Arrays.asList("Option A", "Option B");
        repository.save(new Poll("Poll 1", "Description", options, "user123", null));
        repository.save(new Poll("Poll 2", "Description", options, "user456", null));
        
        assertEquals(2, repository.count());
        
        repository.clear();
        
        assertEquals(0, repository.count());
        assertEquals(0, repository.findAll().size());
    }

    @Test
    @DisplayName("Should handle updates to existing polls")
    void shouldHandleUpdatesToExistingPolls() {
        List<String> options = Arrays.asList("Option A", "Option B");
        Poll poll = new Poll("Test Poll", "Description", options, "user123", null);
        repository.save(poll);
        
        // Simulate a change
        poll.deactivate();
        repository.save(poll);
        
        Poll updated = repository.findById(poll.getPollId());
        assertFalse(updated.isActive());
    }
}