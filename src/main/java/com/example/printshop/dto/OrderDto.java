package com.example.printshop.dto;

import com.example.printshop.model.Order;
import com.example.printshop.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record OrderDto(Long id, String customerName, OrderStatus status, LocalDate dueDate,
                       LocalDateTime createdAt, BigDecimal total, List<OrderItemDto> items) {

    public static OrderDto from(Order order) {
        return new OrderDto(order.getId(), order.getCustomer().getName(), order.getStatus(),
                order.getDueDate(), order.getCreatedAt(), order.getTotal(),
                order.getItems().stream().map(OrderItemDto::from).toList());
    }
}