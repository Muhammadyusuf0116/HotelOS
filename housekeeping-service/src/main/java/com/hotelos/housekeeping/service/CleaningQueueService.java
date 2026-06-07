package com.hotelos.housekeeping.service;

import com.hotelos.housekeeping.model.CleaningTask;
import com.hotelos.housekeeping.model.RoomCleaningStatus;
import com.hotelos.housekeeping.repository.CleaningTaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CleaningQueueService {

    private final CleaningTaskRepository taskRepository;

    public CleaningQueueService(CleaningTaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public void enqueue(Long roomId) {
        // Prevent adding duplicate active tasks for the same room
        if (taskRepository.findByRoomIdAndStatusNot(roomId, RoomCleaningStatus.CLEAN).isPresent()) {
            return;
        }

        CleaningTask task = new CleaningTask(null, roomId, RoomCleaningStatus.DIRTY, "NORMAL", null);
        taskRepository.save(task);
        System.out.println("CleaningQueueService: Enqueued DIRTY task for Room ID: " + roomId);
    }

    public List<CleaningTask> getActiveTasks() {
        return taskRepository.findAll();
    }
}
// Object-Oriented & Procedural blend: Manages domain entities through structured database queries.
