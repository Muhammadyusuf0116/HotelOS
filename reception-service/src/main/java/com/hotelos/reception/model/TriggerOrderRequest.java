package com.hotelos.reception.model;

import lombok.Data;
import java.util.List;

@Data
public class TriggerOrderRequest {
    private Long roomId;
    private List<OrderItemDto> items;

    @Data
    public static class OrderItemDto {
        private String name;
        private Double price;
        private Integer quantity;
    }
}
