package com.hotelos.housekeeping.broker;

import com.hotelos.housekeeping.config.RabbitMQConfig;
import com.hotelos.housekeeping.service.CleaningQueueService;
import com.hotelos.housekeeping.service.TaskAssignmentService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class RoomVacatedConsumer {

    private final CleaningQueueService queueService;
    private final TaskAssignmentService assignmentService;

    public RoomVacatedConsumer(CleaningQueueService queueService,
                               TaskAssignmentService assignmentService) {
        this.queueService = queueService;
        this.assignmentService = assignmentService;
    }

    @RabbitListener(queues = RabbitMQConfig.HOUSEKEEPING_VACATED_QUEUE)
    public void consumeRoomVacated(Map<String, Object> message) {
        try {
            Long roomId = Long.valueOf(message.get("roomId").toString());
            System.out.println("RoomVacatedConsumer: Received room.vacated for Room ID: " + roomId);
            queueService.enqueue(roomId);

            // Trigger task assignments immediately
            assignmentService.assignPendingTasks();
        } catch (Exception e) {
            System.err.println("Error consuming room.vacated: " + e.getMessage());
        }
    }
}
