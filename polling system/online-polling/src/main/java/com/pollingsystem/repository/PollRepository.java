package com.pollingsystem.repository;

import com.pollingsystem.model.*;
import java.util.*;

public interface PollRepository {
    Poll save(Poll poll);
    Poll findById(String pollId);
    List<Poll> findAll();
    void deleteById(String pollId);
    List<Poll> findByCreatorUserId(String userId);
    boolean existsById(String pollId);
}