package com.pollingsystem.service;

import com.pollingsystem.model.*;
import com.pollingsystem.repository.PollRepository;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class PollService {
    private final PollRepository pollRepository;
    private final Map<String, List<Vote>> votes = new ConcurrentHashMap<>();

    public PollService(PollRepository pollRepository) {
        this.pollRepository = pollRepository;
    }

    public Poll createPoll(String title, String description, List<String> options, String creatorUserId, LocalDateTime endAt) {
        Poll poll = new Poll(title, description, options, creatorUserId, endAt);
        pollRepository.save(poll);
        votes.put(poll.getPollId(), new ArrayList<>());
        return poll;
    }

    public Poll getPoll(String pollId) {
        return pollRepository.findById(pollId);
    }

    public List<Poll> getAllActivePolls() {
        List<Poll> activePolls = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        
        for (Poll poll : pollRepository.findAll()) {
            if (poll.isActive() && (poll.getEndAt() == null || poll.getEndAt().isAfter(now))) {
                activePolls.add(poll);
            }
        }
        return activePolls;
    }

    public List<Poll> getPollsByUser(String userId) {
        if (userId == null) {
            return new ArrayList<>();
        }
        return pollRepository.findByCreatorUserId(userId);
    }

    public void closePoll(String pollId, String requesterUserId) {
        Poll poll = pollRepository.findById(pollId);
        if (poll == null) {
            throw new IllegalArgumentException("Poll not found: " + pollId);
        }
        if (!poll.getCreatorUserId().equals(requesterUserId)) {
            throw new SecurityException("Only the poll creator can close the poll");
        }
        
        poll.deactivate();
        pollRepository.save(poll);
    }

    public Vote castVote(String pollId, String userId, String option) {
        Poll poll = pollRepository.findById(pollId);
        if (poll == null) {
            throw new IllegalArgumentException("Poll not found: " + pollId);
        }
        if (!poll.isActive()) {
            throw new IllegalStateException("Poll is not active");
        }
        if (poll.hasUserVoted(userId)) {
            throw new IllegalStateException("User has already voted in this poll");
        }
        if (!poll.getOptions().contains(option)) {
            throw new IllegalArgumentException("Invalid option: " + option);
        }
        if (poll.getEndAt() != null && poll.getEndAt().isBefore(LocalDateTime.now())) {
            poll.deactivate();
            pollRepository.save(poll);
            throw new IllegalStateException("Poll has ended");
        }

        Vote vote = new Vote(pollId, userId, option);
        poll.addVote(userId, option);
        votes.computeIfAbsent(pollId, k -> new ArrayList<>()).add(vote);
        pollRepository.save(poll);
        
        return vote;
    }

    public PollResult getPollResults(String pollId) {
        Poll poll = pollRepository.findById(pollId);
        if (poll == null) {
            throw new IllegalArgumentException("Poll not found: " + pollId);
        }

        PollResult result = new PollResult(pollId, poll.getOptions());
        List<Vote> pollVotes = votes.getOrDefault(pollId, new ArrayList<>());
        
        for (Vote vote : pollVotes) {
            result.addVote(vote.getOption());
        }
        
        return result;
    }

    public boolean hasUserVoted(String pollId, String userId) {
        Poll poll = pollRepository.findById(pollId);
        return poll != null && poll.hasUserVoted(userId);
    }

    public void deletePoll(String pollId, String requesterUserId) {
        Poll poll = pollRepository.findById(pollId);
        if (poll == null) {
            throw new IllegalArgumentException("Poll not found: " + pollId);
        }
        if (!poll.getCreatorUserId().equals(requesterUserId)) {
            throw new SecurityException("Only the poll creator can delete the poll");
        }
        
        pollRepository.deleteById(pollId);
        votes.remove(pollId);
    }
}
