package com.pollingsystem.repository;

import com.pollingsystem.model.Poll;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryPollRepository implements PollRepository {
    private final Map<String, Poll> polls = new ConcurrentHashMap<>();

    @Override
    public Poll save(Poll poll) {
        if (poll == null) {
            throw new IllegalArgumentException("Poll cannot be null");
        }
        polls.put(poll.getPollId(), poll);
        return poll;
    }

    @Override
    public Poll findById(String pollId) {
        if (pollId == null) {
            return null;
        }
        return polls.get(pollId);
    }

    @Override
    public List<Poll> findAll() {
        return new ArrayList<>(polls.values());
    }

    @Override
    public void deleteById(String pollId) {
        if (pollId != null) {
            polls.remove(pollId);
        }
    }

    @Override
    public List<Poll> findByCreatorUserId(String userId) {
        if (userId == null) {
            return new ArrayList<>();
        }
        List<Poll> result = new ArrayList<>();
        for (Poll poll : polls.values()) {
            if (userId.equals(poll.getCreatorUserId())) {
                result.add(poll);
            }
        }
        return result;
    }

    @Override
    public boolean existsById(String pollId) {
        if (pollId == null) {
            return false;
        }
        return polls.containsKey(pollId);
    }
    
    public int count() {
        return polls.size();
    }
    
    public void clear() {
        polls.clear();
    }
}