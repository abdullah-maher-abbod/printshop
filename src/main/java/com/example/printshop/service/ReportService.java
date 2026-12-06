package com.example.printshop.service;

import com.example.printshop.dto.OrderDto;
import com.example.printshop.model.OrderStatus;
import com.example.printshop.repository.OrderRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private final OrderRepository orders;

    public ReportService(OrderRepository orders) {
        this.orders = orders;
    }

    public List<OrderDto> allOrders() {
        return orders.findAllWithDetails().stream().map(OrderDto::from).toList();
    }

    public Optional<OrderDto> order(Long id) {
        return orders.findDetailById(id).map(OrderDto::from);
    }

    public Map<OrderStatus, Long> countsByStatus() {
        Map<OrderStatus, Long> counts = new EnumMap<>(OrderStatus.class);
        for (OrderStatus status : OrderStatus.values()) {
            counts.put(status, orders.countByStatus(status));
        }
        return counts;
    }

    public BigDecimal openOrdersTotal() {
        return allOrders().stream()
                .filter(o -> o.status() != OrderStatus.DELIVERED && o.status() != OrderStatus.CANCELLED)
                .map(OrderDto::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
