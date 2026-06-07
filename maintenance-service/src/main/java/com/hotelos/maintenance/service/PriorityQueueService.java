package com.hotelos.maintenance.service;

import com.hotelos.maintenance.model.MaintenanceRequest;
import com.hotelos.maintenance.repository.RequestRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PriorityQueueService {

    private final RequestRepository requestRepository;

    public PriorityQueueService(RequestRepository requestRepository) {
        this.requestRepository = requestRepository;
    }

    public List<MaintenanceRequest> getSortedQueue() {
        List<MaintenanceRequest> requests = requestRepository.findByStatus("REPORTED");
        return sort(new ArrayList<>(requests));
    }

    /**
     * BTEC LO1: Custom Insertion Sort Algorithm.
     * Orders descending by Priority Weight (Critical=4, Low=1).
     * If weights are equal, orders ascending by CreatedAt (FIFO).
     */
    private List<MaintenanceRequest> sort(List<MaintenanceRequest> list) {
        int n = list.size();
        for (int i = 1; i < n; ++i) {
            MaintenanceRequest key = list.get(i);
            int j = i - 1;

            while (j >= 0 && compare(list.get(j), key) > 0) {
                list.set(j + 1, list.get(j));
                j = j - 1;
            }
            list.set(j + 1, key);
        }
        return list;
    }

    private int compare(MaintenanceRequest r1, MaintenanceRequest r2) {
        if (r1.getPriorityWeight() != r2.getPriorityWeight()) {
            return r2.getPriorityWeight() - r1.getPriorityWeight(); // Higher priority first
        }
        return r1.getCreatedAt().compareTo(r2.getCreatedAt()); // FIFO tie-breaker
    }
}
