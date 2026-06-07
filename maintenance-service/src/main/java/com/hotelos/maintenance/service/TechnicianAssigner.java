package com.hotelos.maintenance.service;

import com.hotelos.maintenance.model.MaintenanceRequest;
import com.hotelos.maintenance.model.Technician;
import com.hotelos.maintenance.repository.RequestRepository;
import com.hotelos.maintenance.repository.TechnicianRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class TechnicianAssigner {

    private final RequestRepository requestRepository;
    private final TechnicianRepository technicianRepository;
    private final PriorityQueueService priorityQueueService;

    public TechnicianAssigner(RequestRepository requestRepository,
                              TechnicianRepository technicianRepository,
                              PriorityQueueService priorityQueueService) {
        this.requestRepository = requestRepository;
        this.technicianRepository = technicianRepository;
        this.priorityQueueService = priorityQueueService;
    }

    @PostConstruct
    public void initTechs() {
        if (technicianRepository.count() == 0) {
            technicianRepository.saveAll(Arrays.asList(
                    new Technician(null, "Sobir Umarov", "Plumber", true),
                    new Technician(null, "Vali Aliyev", "Electrician", true),
                    new Technician(null, "Eldor Tursunov", "General", true)
            ));
        }
    }

    @Transactional
    public void assignPendingRequests() {
        List<Technician> freeTechs = technicianRepository.findByAvailable(true);
        if (freeTechs.isEmpty()) return;

        List<MaintenanceRequest> sortedQueue = priorityQueueService.getSortedQueue();
        if (sortedQueue.isEmpty()) return;

        int assignments = Math.min(freeTechs.size(), sortedQueue.size());
        for (int i = 0; i < assignments; i++) {
            Technician tech = freeTechs.get(i);
            MaintenanceRequest request = sortedQueue.get(i);

            tech.setAvailable(false);
            technicianRepository.save(tech);

            request.setAssignedTechnician(tech);
            request.setStatus("ASSIGNED");
            requestRepository.save(request);

            System.out.println("TechnicianAssigner: Assigned Technician " + tech.getName() + " to Request ID: " + request.getId());
        }
    }

    public List<Technician> getAllTechnicians() {
        return technicianRepository.findAll();
    }
}
