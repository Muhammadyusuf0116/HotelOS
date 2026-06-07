package com.hotelos.reception.service;

import com.hotelos.reception.exception.ValidationException;
import org.springframework.stereotype.Service;

@Service
public class InputValidatorService {

    public void validateCheckIn(String guestName, String passportNumber, int plannedNights) {
        if (guestName == null || guestName.trim().isEmpty()) {
            throw new ValidationException("Guest name must not be blank.");
        }
        if (passportNumber == null || passportNumber.trim().isEmpty()) {
            throw new ValidationException("Passport number must not be blank.");
        }
        if (plannedNights <= 0) {
            throw new ValidationException("Planned nights must be at least 1.");
        }
    }

    public void validateRoomNumber(String roomNumber) {
        if (roomNumber == null || roomNumber.trim().isEmpty()) {
            throw new ValidationException("Room number must not be empty.");
        }
    }
}
// Procedural programming is demonstrated by sequential validation steps.
