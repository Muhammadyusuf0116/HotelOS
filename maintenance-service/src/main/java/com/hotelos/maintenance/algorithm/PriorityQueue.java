package com.hotelos.maintenance.algorithm;

import com.hotelos.maintenance.model.MaintenanceIssue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A custom thread-safe Priority Queue implementation for MaintenanceIssues.
 * Demonstrates basic data structure design and sorting algorithms (LO1, LO3).
 */
public class PriorityQueue {

    private final List<MaintenanceIssue> elements = new ArrayList<>();

    /**
     * Enqueues an issue and sorts it immediately based on priority weight and timestamp.
     */
    public synchronized void enqueue(MaintenanceIssue issue) {
        if (issue == null) return;
        elements.add(issue);
        sort();
    }

    /**
     * Dequeues and returns the highest priority issue.
     */
    public synchronized Optional<MaintenanceIssue> dequeue() {
        if (elements.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(elements.remove(0));
    }

    public synchronized List<MaintenanceIssue> getElements() {
        return new ArrayList<>(elements);
    }

    public synchronized Optional<MaintenanceIssue> findById(String issueId) {
        return elements.stream()
                .filter(i -> i.getIssueId().equals(issueId))
                .findFirst();
    }

    public synchronized boolean remove(MaintenanceIssue issue) {
        return elements.remove(issue);
    }

    /**
     * Core sorting logic (LO1). Custom Insertion Sort.
     * Orders descending by Priority Weight (Critical=4, Low=1).
     * If weights are equal, orders ascending by CreatedAt Timestamp (FIFO).
     */
    private void sort() {
        // Insertion Sort implementation
        int n = elements.size();
        for (int i = 1; i < n; ++i) {
            MaintenanceIssue key = elements.get(i);
            int j = i - 1;

            while (j >= 0 && compare(elements.get(j), key) > 0) {
                elements.set(j + 1, elements.get(j));
                j = j - 1;
            }
            elements.set(j + 1, key);
        }
    }

    /**
     * Returns positive if r1 should be placed AFTER r2 (i.e. r1 has lower priority than r2).
     */
    private int compare(MaintenanceIssue r1, MaintenanceIssue r2) {
        // Step 1: Compare priority weights
        if (r1.getPriorityWeight() != r2.getPriorityWeight()) {
            // Higher priority weight should come first, so higher weight means "smaller index" (negative).
            // Hence, if r1 weight < r2 weight, return positive.
            return r2.getPriorityWeight() - r1.getPriorityWeight();
        }
        
        // Step 2: Compare timestamps (older timestamp comes first - FIFO)
        if (r1.getCreatedAt() == null || r2.getCreatedAt() == null) return 0;
        return r1.getCreatedAt().compareTo(r2.getCreatedAt());
    }
}
