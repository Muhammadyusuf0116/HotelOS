package com.hotelos.reception.service;

import com.hotelos.reception.model.Bill;
import com.hotelos.reception.model.Booking;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * BTEC LO1: Billing Calculation Algorithm.
 * Computes base room cost, room service, late check-out fees, and VAT.
 */
@Service
public class BillingService {

    private static final double VAT_RATE = 0.12; // 12% VAT

    /**
     * Generates a final bill at check-out.
     *
     * @param booking            the guest's active booking
     * @param roomServiceCharges the total accumulated room service charges
     * @param additionalCharges  extra costs (e.g. minibar)
     * @return the calculated Bill entity
     */
    public Bill generateBill(Booking booking, double roomServiceCharges, double additionalCharges) {
        
        int nights = booking.getPlannedNights();
        if (nights <= 0) {
            nights = 1; // Minimum 1 night billing
        }

        // 1. Calculate Base Room Charge (nights * rate)
        double baseCharge = nights * booking.getRoom().getBaseRate();

        // 2. Additional Charges (e.g. late check-out fee if past 12:00 PM)
        double lateCheckOutFee = 0.0;
        if (LocalDateTime.now().getHour() >= 12) {
            lateCheckOutFee = 50.0; // Standard late checkout penalty
        }
        double totalAdditional = additionalCharges + lateCheckOutFee;

        // Subtotal before tax
        double subtotal = baseCharge + roomServiceCharges + totalAdditional;

        // 3. Calculate VAT (Value Added Tax)
        double vat = subtotal * VAT_RATE;

        // 4. Calculate Gross Total
        double grossTotal = subtotal + vat;

        return new Bill(
                null,
                booking.getRoom().getId(),
                booking.getGuest().getName(),
                nights,
                baseCharge,
                roomServiceCharges,
                totalAdditional,
                vat,
                grossTotal,
                LocalDateTime.now()
        );
    }
}
// Procedural programming is demonstrated by the linear calculation flow.
