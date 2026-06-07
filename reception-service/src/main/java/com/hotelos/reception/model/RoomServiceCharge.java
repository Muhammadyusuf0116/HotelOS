package com.hotelos.reception.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomServiceCharge {
    private String itemName;
    private double price;
    private int quantity;

    public double getTotal() {
        return price * quantity;
    }
}
