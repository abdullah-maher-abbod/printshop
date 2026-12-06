package com.example.printshop.repository;

import com.example.printshop.model.Order;
import com.example.printshop.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByStatusOrderByCreatedAtDesc(OrderStatus status);

    @Query("select distinct o from Order o " +
            "join fetch o.customer " +
            "left join fetch o.items i " +
            "left join fetch i.product " +
            "order by o.createdAt desc")
    List<Order> findAllWithDetails();

    @Query("select o from Order o " +
            "join fetch o.customer " +
            "left join fetch o.items i " +
            "left join fetch i.product " +
            "where o.id = :id")
    Optional<Order> findDetailById(@Param("id") Long id);

    long countByStatus(OrderStatus status);
}