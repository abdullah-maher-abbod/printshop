package com.example.printshop.dto;

import com.example.printshop.model.OrderItem;

import java.math.BigDecimal;

public record OrderItemDto(String product, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {

    public static OrderItemDto from(OrderItem item) {
        return new OrderItemDto(item.getProduct().getName(), item.getQuantity(),
                item.getUnitPrice(), item.getLineTotal());
    }
}
