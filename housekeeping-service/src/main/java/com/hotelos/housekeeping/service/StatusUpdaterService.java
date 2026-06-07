package com.hotelos.housekeeping.service;

import com.hotelos.housekeeping.config.RabbitMQConfig;
import com.hotelos.housekeeping.model.CleaningTask;
import com.hotelos.housekeeping.model.Housekeeper;
import com.hotelos.housekeeping.model.RoomCleaningStatus;
import com.hotelos.housekeeping.repository.CleaningTaskRepository;
import com.hotelos.housekeeping.repository.HousekeeperRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
public class StatusUpdaterService {

    private final CleaningTaskRepository taskRepository;
    private final HousekeeperRepository housekeeperRepository;
    private final RabbitTemplate rabbitTemplate;

    public StatusUpdaterService(CleaningTaskRepository taskRepository,
                                HousekeeperRepository housekeeperRepository,
                                RabbitTemplate rabbitTemplate) {
        this.taskRepository = taskRepository;
        this.housekeeperRepository = housekeeperRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional
    public void startCleaning(Long taskId) {
        CleaningTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found with ID: " + taskId));

        if (task.getStatus() == RoomCleaningStatus.DIRTY) {
            task.setStatus(RoomCleaningStatus.CLEANING);
            taskRepository.save(task);
            publishStatusChange(task.getRoomId(), RoomCleaningStatus.CLEANING);
        }
    }

    @Transactional
    public void finishCleaning(Long taskId) {
        CleaningTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found with ID: " + taskId));

        if (task.getStatus() == RoomCleaningStatus.CLEANING) {
            task.setStatus(RoomCleaningStatus.CLEAN);
            taskRepository.save(task);

            // Free the assigned housekeeper
            Housekeeper staff = task.getAssignedHousekeeper();
            if (staff != null) {
                staff.setAvailable(true);
                housekeeperRepository.save(staff);
            }

            // Publish status change to Reception
            publishStatusChange(task.getRoomId(), RoomCleaningStatus.CLEAN);
            System.out.println("StatusUpdaterService: Room ID: " + task.getRoomId() + " successfully cleaned.");
        }
    }

    private void publishStatusChange(Long roomId, RoomCleaningStatus status) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("roomId", roomId);
        payload.put("status", status.name());

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                "room.status.changed",
                payload
        );
    }
}
