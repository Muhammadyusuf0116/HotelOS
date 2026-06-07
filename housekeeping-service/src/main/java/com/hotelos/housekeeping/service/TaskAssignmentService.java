package com.hotelos.housekeeping.service;

import com.hotelos.housekeeping.model.CleaningTask;
import com.hotelos.housekeeping.model.Housekeeper;
import com.hotelos.housekeeping.model.RoomCleaningStatus;
import com.hotelos.housekeeping.repository.CleaningTaskRepository;
import com.hotelos.housekeeping.repository.HousekeeperRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class TaskAssignmentService {

    private final CleaningTaskRepository taskRepository;
    private final HousekeeperRepository housekeeperRepository;

    public TaskAssignmentService(CleaningTaskRepository taskRepository,
                                 HousekeeperRepository housekeeperRepository) {
        this.taskRepository = taskRepository;
        this.housekeeperRepository = housekeeperRepository;
    }

    @PostConstruct
    public void initStaff() {
        if (housekeeperRepository.count() == 0) {
            housekeeperRepository.saveAll(Arrays.asList(
                    new Housekeeper(null, "Fatima Dada", true),
                    new Housekeeper(null, "Malika Valiyeva", true),
                    new Housekeeper(null, "Sabina Umarova", true)
            ));
        }
    }

    @Transactional
    public void assignPendingTasks() {
        List<Housekeeper> freeStaff = housekeeperRepository.findByAvailable(true);
        if (freeStaff.isEmpty()) return;

        List<CleaningTask> dirtyTasks = taskRepository.findByStatus(RoomCleaningStatus.DIRTY);
        if (dirtyTasks.isEmpty()) return;

        int assignmentsCount = Math.min(freeStaff.size(), dirtyTasks.size());
        for (int i = 0; i < assignmentsCount; i++) {
            Housekeeper staff = freeStaff.get(i);
            CleaningTask task = dirtyTasks.get(i);

            staff.setAvailable(false);
            housekeeperRepository.save(staff);

            task.setAssignedHousekeeper(staff);
            task.setStatus(RoomCleaningStatus.CLEANING);
            taskRepository.save(task);

            System.out.println("TaskAssignmentService: Assigned Housekeeper " + staff.getName() + " to Room ID: " + task.getRoomId());
        }
    }

    public List<Housekeeper> getAllHousekeepers() {
        return housekeeperRepository.findAll();
    }
}
