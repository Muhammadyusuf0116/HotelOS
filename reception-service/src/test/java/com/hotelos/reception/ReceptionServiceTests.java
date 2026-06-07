package com.hotelos.reception;

import com.hotelos.reception.algorithm.RoomAssignmentAlgorithm;
import com.hotelos.reception.model.*;
import com.hotelos.reception.service.BillingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class ReceptionServiceTests {

    private RoomAssignmentAlgorithm allocationAlgorithm;
    private BillingService billingService;
    private List<Room> rooms;

    @BeforeEach
    public void setUp() {
        allocationAlgorithm = new RoomAssignmentAlgorithm();
        billingService = new BillingService();

        // Seed mock rooms data
        rooms = Arrays.asList(
                // Room 1: Single, Floor 1, Clean, Cleaned 2 hours ago
                new Room(1L, "101", 1, RoomType.SINGLE, RoomStatus.CLEAN, 100.0, LocalDateTime.now().minusHours(2), false),
                // Room 2: Single, Floor 1, Clean, Cleaned 5 hours ago (Longest Clean!)
                new Room(2L, "102", 1, RoomType.SINGLE, RoomStatus.CLEAN, 100.0, LocalDateTime.now().minusHours(5), false),
                // Room 3: Single, Floor 2, Clean, Cleaned 1 hour ago
                new Room(3L, "201", 2, RoomType.SINGLE, RoomStatus.CLEAN, 110.0, LocalDateTime.now().minusHours(1), false),
                // Room 4: Double, Floor 1, Dirty
                new Room(4L, "103", 1, RoomType.DOUBLE, RoomStatus.DIRTY, 150.0, LocalDateTime.now().minusHours(6), true)
        );
    }

    @Test
    public void testRoomAssignment_LongestCleanFirst() {
        // Request: Single room, Floor 1 preference
        Optional<Room> assigned = allocationAlgorithm.assignRoom(rooms, RoomType.SINGLE, 1);
        
        assertTrue(assigned.isPresent());
        // Should select Room 102 (longest clean among floor 1 singles - 5 hours vs 2 hours)
        assertEquals("102", assigned.get().getRoomNumber());
    }

    @Test
    public void testRoomAssignment_FloorPreferenceFallback() {
        // Request: Single room, Floor 3 preference (Floor 3 does not exist, should fallback to any floor)
        Optional<Room> assigned = allocationAlgorithm.assignRoom(rooms, RoomType.SINGLE, 3);
        
        assertTrue(assigned.isPresent());
        // Should select Room 102 (longest clean among all singles)
        assertEquals("102", assigned.get().getRoomNumber());
    }

    @Test
    public void testRoomAssignment_ExcludeDirtyRooms() {
        // Request: Double room (only Room 4 exists, but it is Dirty)
        Optional<Room> assigned = allocationAlgorithm.assignRoom(rooms, RoomType.DOUBLE, null);
        
        assertFalse(assigned.isPresent()); // No clean double rooms available
    }

    @Test
    public void testBillingCalculation() {
        Guest guest = new Guest(1L, "Ali", "AA123", "N/A");
        Room room = rooms.get(0); // Room 101, rate $100
        Booking booking = new Booking(1L, guest, room, LocalDateTime.now().minusDays(3), null, 3, "ACTIVE", 25.0);

        // Run billing calculation
        Bill bill = billingService.generateBill(booking, booking.getServiceCharges(), 10.0);

        assertNotNull(bill);
        assertEquals("Ali", bill.getGuestName());
        assertEquals(3, bill.getNights());
        assertEquals(300.0, bill.getBaseCharge()); // 3 nights * $100
        assertEquals(25.0, bill.getServiceCharge()); // $25.0 room service
        
        // Late fee is dependent on test run hour, check that VAT and total are computed mathematically correct
        double subtotal = bill.getBaseCharge() + bill.getServiceCharge() + bill.getLateFee();
        double expectedVat = subtotal * 0.12;
        double expectedTotal = subtotal + expectedVat;

        assertEquals(expectedVat, bill.getVat(), 0.01);
        assertEquals(expectedTotal, bill.getTotal(), 0.01);
    }
}
