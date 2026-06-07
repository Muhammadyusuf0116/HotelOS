package com.hotelos.reception.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "bills")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Bill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long roomId;

    private String guestName;

    private int nights;

    private double baseCharge;

    private double serviceCharge;

    private double lateFee;

    private double vat;

    private double total;

    private LocalDateTime checkoutTime;
}
