package com.pollingsystem.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PollResult {
    private String pollId;
    private List<String> options;
    private Map<String, Integer> voteCount;
    private int totalVotes;

    public PollResult(String pollId, List<String> options) {
        this.pollId = pollId;
        this.options = options;
        this.voteCount = new HashMap<>();
        this.totalVotes = 0;
        
        // Initialize vote count for all options
        for (String option : options) {
            voteCount.put(option, 0);
        }
    }

    public String getPollId() {
        return pollId;
    }

    public List<String> getOptions() {
        return Collections.unmodifiableList(options);
    }

    public Map<String, Integer> getVoteCount() {
        return Collections.unmodifiableMap(voteCount);
    }

    public int getTotalVotes() {
        return totalVotes;
    }

    public void addVote(String option) {
        if (option != null && voteCount.containsKey(option)) {
            voteCount.merge(option, 1, Integer::sum);
            totalVotes++;
        }
    }

    public int getVotesForOption(String option) {
        return voteCount.getOrDefault(option, 0);
    }

    public double getPercentageForOption(String option) {
        if (totalVotes == 0) return 0.0;
        int votes = getVotesForOption(option);
        return (double) votes / totalVotes * 100;
    }

    public String getWinningOption() {
        String winningOption = null;
        int maxVotes = 0;
        
        for (Map.Entry<String, Integer> entry : voteCount.entrySet()) {
            if (entry.getValue() > maxVotes) {
                maxVotes = entry.getValue();
                winningOption = entry.getKey();
            }
        }
        
        return winningOption;
    }

    @Override
    public String toString() {
        return "PollResult{" +
                "pollId='" + pollId + '\'' +
                ", voteCount=" + voteCount +
                ", totalVotes=" + totalVotes +
                '}';
    }
}