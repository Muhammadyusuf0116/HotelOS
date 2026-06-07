package com.hotelos.reception.broker;

import com.hotelos.reception.config.RabbitMQConfig;
import com.hotelos.reception.model.Room;
import com.hotelos.reception.model.RoomStatus;
import com.hotelos.reception.repository.RoomRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;

@Component
public class RoomStatusConsumer {

    private final RoomRepository roomRepository;

    public RoomStatusConsumer(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @RabbitListener(queues = RabbitMQConfig.RECEPTION_HOUSEKEEPING_QUEUE)
    public void consumeRoomStatusChange(Map<String, Object> message) {
        try {
            Long roomId = Long.valueOf(message.get("roomId").toString());
            String status = message.get("status").toString();

            Room room = roomRepository.findById(roomId).orElse(null);
            if (room != null) {
                room.setStatus(RoomStatus.valueOf(status));
                if (RoomStatus.CLEAN.name().equals(status)) {
                    room.setLastCleanedAt(LocalDateTime.now());
                }
                roomRepository.save(room);
                System.out.println("RoomStatusConsumer: Updated Room " + room.getRoomNumber() + " to " + status);
            }
        } catch (Exception e) {
            System.err.println("Error consuming room.status.changed: " + e.getMessage());
        }
    }
}
// Event-Driven Programming: Consumer responds to asynchronous messages from the broker.
