package com.hotelos.reception.controller;

import com.hotelos.reception.model.Bill;
import com.hotelos.reception.service.ReceptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reception")
@Tag(name = "Reception Service")
public class CheckOutController {

    private final ReceptionService receptionService;

    public CheckOutController(ReceptionService receptionService) {
        this.receptionService = receptionService;
    }

    @PostMapping("/checkout")
    @Operation(
            summary = "Check Out Guest",
            description = "Calculates final room billing, sets room dirty, and publishes vacated event"
    )
    public ResponseEntity<Bill> checkOut(@RequestBody CheckOutDto request) {
        Bill bill = receptionService.checkOut(request.getRoomId());
        return ResponseEntity.ok(bill);
    }

    @Data
    public static class CheckOutDto {
        private Long roomId;
    }
}
