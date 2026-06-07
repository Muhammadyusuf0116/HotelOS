package com.hotelos.reception.broker;

import com.hotelos.reception.config.RabbitMQConfig;
import com.hotelos.reception.model.Booking;
import com.hotelos.reception.repository.BookingRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class OrderStatusConsumer {

    private final BookingRepository bookingRepository;

    public OrderStatusConsumer(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @RabbitListener(queues = RabbitMQConfig.RECEPTION_ORDERS_QUEUE)
    public void consumeOrderStatusChange(Map<String, Object> message) {
        try {
            Long roomId = Long.valueOf(message.get("roomId").toString());
            String status = message.get("status").toString();
            double totalCharge = Double.parseDouble(message.get("totalCharge").toString());

            if ("DELIVERED".equalsIgnoreCase(status)) {
                // Find active booking for the room and add charges
                Booking booking = bookingRepository.findByRoomIdAndStatus(roomId, "ACTIVE").orElse(null);
                if (booking != null) {
                    booking.setServiceCharges(booking.getServiceCharges() + totalCharge);
                    bookingRepository.save(booking);
                    System.out.println("OrderStatusConsumer: Added $" + totalCharge + " room service charges to Booking ID: " + booking.getId());
                }
            }
        } catch (Exception e) {
            System.err.println("Error consuming room.service.status: " + e.getMessage());
        }
    }
}
// Event-Driven Programming: Updates database state in response to queue updates.
