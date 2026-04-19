package com.pollingsystem;

import com.pollingsystem.model.*;
import com.pollingsystem.repository.InMemoryPollRepository;
import com.pollingsystem.service.PollService;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public class PollingSystemDemo {
    
    public static void main(String[] args) {
        System.out.println("=====================================");
        System.out.println("Online Polling System Demo");
        System.out.println("=====================================\n");
        
        // Initialize the repository and service
        InMemoryPollRepository repository = new InMemoryPollRepository();
        PollService pollService = new PollService(repository);
        
        // Create users
        System.out.println("1. Creating users...");
        User admin = new User("admin123", "Admin User", "admin@example.com");
        User user1 = new User("user001", "John Doe", "john@example.com");
        User user2 = new User("user002", "Jane Smith", "jane@example.com");
        User user3 = new User("user003", "Bob Wilson", "bob@example.com");
        System.out.println("   ✓ Users created\n");
        
        // Create a poll
        System.out.println("2. Creating a poll...");
        List<String> options = Arrays.asList("Java", "Python", "JavaScript", "C++");
        LocalDateTime endDate = LocalDateTime.now().plusDays(7);
        
        Poll poll = pollService.createPoll(
            "Favorite Programming Language",
            "Which programming language do you prefer for backend development?",
            options,
            admin.getUserId(),
            endDate
        );
        System.out.println("   ✓ Poll created: " + poll.getTitle());
        System.out.println("   ✓ Poll ID: " + poll.getPollId());
        System.out.println("   ✓ Options: " + poll.getOptions() + "\n");
        
        // Cast votes
        System.out.println("3. Casting votes...");
        try {
            pollService.castVote(poll.getPollId(), user1.getUserId(), "Java");
            System.out.println("   ✓ " + user1.getUsername() + " voted for Java");
            
            pollService.castVote(poll.getPollId(), user2.getUserId(), "Python");
            System.out.println("   ✓ " + user2.getUsername() + " voted for Python");
            
            pollService.castVote(poll.getPollId(), user3.getUserId(), "Java");
            System.out.println("   ✓ " + user3.getUsername() + " voted for Java");
        } catch (Exception e) {
            System.err.println("   ✗ Error casting vote: " + e.getMessage());
        }
        System.out.println();
        
        // Check results
        System.out.println("4. Viewing poll results...");
        PollResult results = pollService.getPollResults(poll.getPollId());
        System.out.println("   Total votes: " + results.getTotalVotes());
        System.out.println("   Results:");
        for (String option : poll.getOptions()) {
            int votes = results.getVotesForOption(option);
            double percentage = results.getPercentageForOption(option);
            System.out.printf("   ✓ %s: %d votes (%.1f%%)\n", option, votes, percentage);
        }
        System.out.println("   ✓ Winning option: " + results.getWinningOption());
        System.out.println();
        
        // Create another poll
        System.out.println("5. Creating another poll...");
        List<String> frameworkOptions = Arrays.asList("Spring Boot", "Django", "Express.js", "Laravel");
        Poll frameworkPoll = pollService.createPoll(
            "Best Web Framework",
            "Which web framework do you prefer?",
            frameworkOptions,
            admin.getUserId(),
            null  // No end date
        );
        System.out.println("   ✓ Poll created: " + frameworkPoll.getTitle());
        System.out.println();
        
        // List all active polls
        System.out.println("6. Listing all active polls...");
        List<Poll> activePolls = pollService.getAllActivePolls();
        System.out.println("   ✓ Found " + activePolls.size() + " active polls:");
        for (Poll p : activePolls) {
            System.out.println("     - " + p.getTitle() + " (ID: " + p.getPollId() + ")");
        }
        System.out.println();
        
        // Try duplicate vote (should fail)
        System.out.println("7. Testing duplicate vote prevention...");
        try {
            pollService.castVote(poll.getPollId(), user1.getUserId(), "Python");
            System.out.println("   ✗ Should have failed!");
        } catch (IllegalStateException e) {
            System.out.println("   ✓ Correctly prevented duplicate vote: " + e.getMessage());
        }
        System.out.println();
        
        // Close the first poll
        System.out.println("8. Closing the first poll...");
        pollService.closePoll(poll.getPollId(), admin.getUserId());
        System.out.println("   ✓ Poll closed by admin");
        
        // Try to vote in closed poll (should fail)
        System.out.println("9. Testing closed poll voting...");
        try {
            User user4 = new User("user004", "Alice Brown", "alice@example.com");
            pollService.castVote(poll.getPollId(), user4.getUserId(), "JavaScript");
            System.out.println("   ✗ Should have failed!");
        } catch (IllegalStateException e) {
            System.out.println("   ✓ Correctly prevented voting in closed poll: " + e.getMessage());
        }
        System.out.println();
        
        // Final results
        System.out.println("10. Final results for first poll:");
        PollResult finalResults = pollService.getPollResults(poll.getPollId());
        System.out.println("   Total votes: " + finalResults.getTotalVotes());
        for (String option : poll.getOptions()) {
            int votes = finalResults.getVotesForOption(option);
            double percentage = finalResults.getPercentageForOption(option);
            String bar = "█".repeat(Math.max(1, (int) (percentage / 2)));
            System.out.printf("   %s %-15s: %3d votes (%5.1f%%) %s\n", 
                            bar, option, votes, percentage, option.equals(finalResults.getWinningOption()) ? "🏆" : "");
        }
        System.out.println();
        
        System.out.println("=====================================");
        System.out.println("Demo completed successfully!");
        System.out.println("=====================================");
    }
}