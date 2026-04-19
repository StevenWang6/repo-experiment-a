package com.pollingsystem.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Vote {
    private String pollId;
    private String userId;
    private String option;
    private LocalDateTime timestamp;

    public Vote(String pollId, String userId, String option) {
        if (pollId == null || pollId.trim().isEmpty()) {
            throw new IllegalArgumentException("Poll ID cannot be null or empty");
        }
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
        if (option == null || option.trim().isEmpty()) {
            throw new IllegalArgumentException("Option cannot be null or empty");
        }
        this.pollId = pollId;
        this.userId = userId;
        this.option = option;
        this.timestamp = LocalDateTime.now();
    }

    public String getPollId() {
        return pollId;
    }

    public String getUserId() {
        return userId;
    }

    public String getOption() {
        return option;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Vote vote = (Vote) o;
        return Objects.equals(pollId, vote.pollId) && Objects.equals(userId, vote.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pollId, userId);
    }

    @Override
    public String toString() {
        return "Vote{" +
                "pollId='" + pollId + '\'' +
                ", userId='" + userId + '\'' +
                ", option='" + option + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}