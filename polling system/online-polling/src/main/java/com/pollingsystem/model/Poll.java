package com.pollingsystem.model;

import java.time.LocalDateTime;
import java.util.*;

public class Poll {
    private String pollId;
    private String title;
    private String description;
    private List<String> options;
    private String creatorUserId;
    private LocalDateTime createdAt;
    private LocalDateTime endAt;
    private boolean isActive;
    private Set<String> votedUserIds;

    public Poll(String title, String description, List<String> options, String creatorUserId, LocalDateTime endAt) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or empty");
        }
        if (options == null || options.size() < 2) {
            throw new IllegalArgumentException("Poll must have at least 2 options");
        }
        if (creatorUserId == null || creatorUserId.trim().isEmpty()) {
            throw new IllegalArgumentException("Creator user ID cannot be null or empty");
        }
        
        this.pollId = UUID.randomUUID().toString();
        this.title = title;
        this.description = description;
        this.options = new ArrayList<>(options);
        this.creatorUserId = creatorUserId;
        this.createdAt = LocalDateTime.now();
        this.endAt = endAt;
        this.isActive = endAt == null || endAt.isAfter(LocalDateTime.now());
        this.votedUserIds = new HashSet<>();
    }

    public String getPollId() {
        return pollId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getOptions() {
        return Collections.unmodifiableList(options);
    }

    public String getCreatorUserId() {
        return creatorUserId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getEndAt() {
        return endAt;
    }

    public boolean isActive() {
        return isActive;
    }

    public Set<String> getVotedUserIds() {
        return Collections.unmodifiableSet(votedUserIds);
    }

    public boolean hasUserVoted(String userId) {
        if (userId == null) return false;
        return votedUserIds.contains(userId);
    }

    public void addVote(String userId, String option) {
        if (userId == null || option == null) {
            throw new IllegalArgumentException("User ID and option cannot be null");
        }
        if (!options.contains(option)) {
            throw new IllegalArgumentException("Invalid option: " + option);
        }
        if (!isActive) {
            throw new IllegalStateException("Poll is not active");
        }
        if (hasUserVoted(userId)) {
            throw new IllegalStateException("User has already voted");
        }
        
        votedUserIds.add(userId);
    }

    public void deactivate() {
        this.isActive = false;
    }

    public void activate() {
        this.isActive = (endAt == null || endAt.isAfter(LocalDateTime.now()));
    }

    @Override
    public String toString() {
        return "Poll{" +
                "pollId='" + pollId + '\'' +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", options=" + options +
                ", creatorUserId='" + creatorUserId + '\'' +
                ", createdAt=" + createdAt +
                ", endAt=" + endAt +
                ", isActive=" + isActive +
                ", votedUserIds=" + votedUserIds.size() +
                '}';
    }
}