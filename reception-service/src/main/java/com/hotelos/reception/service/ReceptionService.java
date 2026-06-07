package com.hotelos.reception.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotelos.reception.algorithm.RoomAllocationAlgorithm;
import com.hotelos.reception.algorithm.RoomAssignmentAlgorithm;
import com.hotelos.reception.broker.RoomVacatedPublisher;
import com.hotelos.reception.handler.DashboardWebSocketHandler;
import com.hotelos.reception.model.*;
import com.hotelos.reception.repository.BillRepository;
import com.hotelos.reception.repository.BookingRepository;
import com.hotelos.reception.repository.GuestRepository;
import com.hotelos.reception.repository.RoomRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class ReceptionService {

    private final RoomRepository roomRepository;
    private final GuestRepository guestRepository;
    private final BookingRepository bookingRepository;
    private final BillRepository billRepository;
    private final RoomAssignmentAlgorithm allocationAlgorithm;
    private final BillingService billingService;
    private final InputValidatorService validator;
    private final RoomVacatedPublisher vacatedPublisher;
    private final DashboardWebSocketHandler webSocketHandler;
    private final ObjectMapper objectMapper;

    public ReceptionService(RoomRepository roomRepository,
                            GuestRepository guestRepository,
                            BookingRepository bookingRepository,
                            BillRepository billRepository,
                            RoomAssignmentAlgorithm allocationAlgorithm,
                            BillingService billingService,
                            InputValidatorService validator,
                            RoomVacatedPublisher vacatedPublisher,
                            DashboardWebSocketHandler webSocketHandler,
                            ObjectMapper objectMapper) {
        this.roomRepository = roomRepository;
        this.guestRepository = guestRepository;
        this.bookingRepository = bookingRepository;
        this.billRepository = billRepository;
        this.allocationAlgorithm = allocationAlgorithm;
        this.billingService = billingService;
        this.validator = validator;
        this.vacatedPublisher = vacatedPublisher;
        this.webSocketHandler = webSocketHandler;
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void initRooms() {
        if (roomRepository.count() == 0) {
            List<Room> initialRooms = Arrays.asList(
                new Room(null, "101", 1, RoomType.SINGLE, RoomStatus.CLEAN, 100.0, LocalDateTime.now().minusHours(4), false),
                new Room(null, "102", 1, RoomType.SINGLE, RoomStatus.CLEAN, 100.0, LocalDateTime.now().minusHours(8), false),
                new Room(null, "103", 1, RoomType.DOUBLE, RoomStatus.CLEAN, 150.0, LocalDateTime.now().minusHours(2), true),
                new Room(null, "104", 1, RoomType.DOUBLE, RoomStatus.CLEAN, 150.0, LocalDateTime.now().minusHours(6), false),
                new Room(null, "105", 1, RoomType.ACCESSIBLE, RoomStatus.CLEAN, 120.0, LocalDateTime.now().minusHours(10), true),
                new Room(null, "201", 2, RoomType.SINGLE, RoomStatus.CLEAN, 110.0, LocalDateTime.now().minusHours(1), false),
                new Room(null, "202", 2, RoomType.DOUBLE, RoomStatus.CLEAN, 160.0, LocalDateTime.now().minusHours(3), true),
                new Room(null, "203", 2, RoomType.DOUBLE, RoomStatus.CLEAN, 160.0, LocalDateTime.now().minusHours(5), false),
                new Room(null, "204", 2, RoomType.SUITE, RoomStatus.CLEAN, 300.0, LocalDateTime.now().minusHours(12), true),
                new Room(null, "205", 2, RoomType.SUITE, RoomStatus.CLEAN, 300.0, LocalDateTime.now().minusHours(15), true)
            );
            roomRepository.saveAll(initialRooms);
        }
    }

    public List<Room> getRooms() {
        return roomRepository.findAll();
    }

    public List<Booking> getBookings() {
        return bookingRepository.findAll();
    }

    /**
     * BTEC Concurrency requirement: Prevent double booking.
     * Declared synchronized and transactional to block competing check-in threads.
     */
    @Transactional
    public synchronized Booking checkIn(String guestName, String passportNumber, RoomType roomType, Integer floorPref, int nights) {
        validator.validateCheckIn(guestName, passportNumber, nights);

        List<Room> allRooms = roomRepository.findAll();
        Optional<Room> allocatedRoomOpt = allocationAlgorithm.assignRoom(allRooms, roomType, floorPref);

        if (allocatedRoomOpt.isPresent()) {
            Room room = allocatedRoomOpt.get();
            
            // Mark Room Occupied
            room.setStatus(RoomStatus.OCCUPIED);
            roomRepository.save(room);

            // Fetch or create guest record
            Guest guest = guestRepository.findByPassportNumber(passportNumber)
                    .orElseGet(() -> new Guest(null, guestName, passportNumber, "N/A"));
            guest = guestRepository.save(guest);

            // Create Booking record
            Booking booking = new Booking(
                    null,
                    guest,
                    room,
                    LocalDateTime.now(),
                    null,
                    nights,
                    "ACTIVE",
                    0.0
            );
            Booking savedBooking = bookingRepository.save(booking);

            broadcastDashboardState();
            return savedBooking;
        } else {
            throw new IllegalStateException("No clean rooms available matching criteria.");
        }
    }

    @Transactional
    public synchronized Optional<Room> checkIn(CheckInRequest request) {
        try {
            Booking booking = checkIn(
                    request.getGuestName(),
                    request.getPassportNumber(),
                    request.getRoomType(),
                    request.getFloorPreference(),
                    request.getPlannedNights()
            );
            return Optional.ofNullable(booking.getRoom());
        } catch (Exception e) {
            System.err.println("Check-in request error: " + e.getMessage());
            return Optional.empty();
        }
    }

    @Transactional
    public synchronized Bill checkOut(Long roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Room not found: " + roomId));

        if (room.getStatus() != RoomStatus.OCCUPIED) {
            throw new IllegalStateException("Room " + room.getRoomNumber() + " is not occupied.");
        }

        // Find Active Booking
        Booking booking = bookingRepository.findByRoomIdAndStatus(roomId, "ACTIVE")
                .orElseThrow(() -> new IllegalStateException("No active booking found for Room ID: " + roomId));

        // Generate Bill (LO1)
        Bill bill = billingService.generateBill(booking, booking.getServiceCharges(), 0.0);
        Bill savedBill = billRepository.save(bill);

        // Update Booking
        booking.setStatus("COMPLETED");
        booking.setCheckOutTime(LocalDateTime.now());
        bookingRepository.save(booking);

        // Update Room Status
        room.setStatus(RoomStatus.DIRTY);
        roomRepository.save(room);

        // Publish room.vacated event to broker (LO2 Event-Driven)
        vacatedPublisher.publishRoomVacated(roomId);

        broadcastDashboardState();
        return savedBill;
    }

    public void broadcastDashboardState() {
        try {
            List<Room> rooms = roomRepository.findAll();
            
            // Limit WebSocket data exposure (Filter sensitive fields)
            List<Map<String, Object>> filteredRooms = new ArrayList<>();
            for (Room room : rooms) {
                Map<String, Object> map = new HashMap<>();
                map.put("roomId", room.getId());
                map.put("roomNumber", room.getRoomNumber());
                map.put("floor", room.getFloor());
                map.put("type", room.getType());
                map.put("status", room.getStatus());
                map.put("baseRate", room.getBaseRate());
                map.put("nearLift", room.isNearLift());
                map.put("lastCleanedAt", room.getLastCleanedAt());
                
                Booking activeBooking = bookingRepository.findByRoomIdAndStatus(room.getId(), "ACTIVE").orElse(null);
                if (activeBooking != null) {
                    map.put("guestName", activeBooking.getGuest().getName()); // Exclude passport
                    map.put("serviceCharges", activeBooking.getServiceCharges());
                } else {
                    map.put("guestName", null);
                    map.put("serviceCharges", 0.0);
                }
                filteredRooms.add(map);
            }

            String stateJson = objectMapper.writeValueAsString(filteredRooms);
            webSocketHandler.broadcast(stateJson);
        } catch (Exception e) {
            System.err.println("Failed to broadcast WebSockets: " + e.getMessage());
        }
    }

    @Transactional
    public void handleHousekeepingUpdate(Map<String, Object> message) {
        try {
            Long roomId = ((Number) message.get("roomId")).longValue();
            String statusStr = (String) message.get("status");
            Room room = roomRepository.findById(roomId).orElse(null);
            if (room != null) {
                room.setStatus(RoomStatus.valueOf(statusStr.toUpperCase()));
                room.setLastCleanedAt(LocalDateTime.now());
                roomRepository.save(room);
                broadcastDashboardState();
                System.out.println("ReceptionService: Updated Room " + room.getRoomNumber() + " status to " + statusStr + " from housekeeping.");
            }
        } catch (Exception e) {
            System.err.println("Failed to process housekeeping update: " + e.getMessage());
        }
    }

    @Transactional
    public void handleRoomServiceUpdate(Map<String, Object> message) {
        try {
            Long roomId = ((Number) message.get("roomId")).longValue();
            Double totalCharge = ((Number) message.get("totalCharge")).doubleValue();
            Booking booking = bookingRepository.findByRoomIdAndStatus(roomId, "ACTIVE").orElse(null);
            if (booking != null) {
                booking.setServiceCharges(booking.getServiceCharges() + totalCharge);
                bookingRepository.save(booking);
                broadcastDashboardState();
                System.out.println("ReceptionService: Added room service charge of " + totalCharge + " to Room " + roomId);
            }
        } catch (Exception e) {
            System.err.println("Failed to process room service update: " + e.getMessage());
        }
    }

    @Transactional
    public void handleMaintenanceUpdate(Map<String, Object> message) {
        try {
            Long roomId = ((Number) message.get("roomId")).longValue();
            String statusStr = (String) message.get("status");
            Room room = roomRepository.findById(roomId).orElse(null);
            if (room != null) {
                room.setStatus(RoomStatus.valueOf(statusStr.toUpperCase()));
                roomRepository.save(room);
                broadcastDashboardState();
                System.out.println("ReceptionService: Updated Room " + room.getRoomNumber() + " status to " + statusStr + " from maintenance.");
            }
        } catch (Exception e) {
            System.err.println("Failed to process maintenance update: " + e.getMessage());
        }
    }

    public void handleOrderCreated(Map<String, Object> message) {
        broadcastDashboardState();
    }

    @Transactional
    public void handleMaintenanceReported(Map<String, Object> message) {
        broadcastDashboardState();
    }
}
