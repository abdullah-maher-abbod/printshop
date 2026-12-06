package com.example.printshop.service;

import com.example.printshop.model.Customer;
import com.example.printshop.model.Order;
import com.example.printshop.model.OrderItem;
import com.example.printshop.model.OrderStatus;
import com.example.printshop.model.Product;
import com.example.printshop.repository.CustomerRepository;
import com.example.printshop.repository.OrderRepository;
import com.example.printshop.repository.ProductRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    public record ItemRequest(Long productId, int quantity) {}

    private final OrderRepository orders;
    private final CustomerRepository customers;
    private final ProductRepository products;

    public OrderService(OrderRepository orders, CustomerRepository customers, ProductRepository products) {
        this.orders = orders;
        this.customers = customers;
        this.products = products;
    }

    @Transactional
    public Order createOrder(Long customerId, LocalDate dueDate, List<ItemRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("An order needs at least one item");
        }
        Customer customer = customers.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + customerId));

        Order order = new Order();
        order.setCustomer(customer);
        order.setDueDate(dueDate);

        for (ItemRequest request : requests) {
            Product product = products.findById(request.productId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found: " + request.productId()));
            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(request.quantity());
            item.setUnitPrice(product.getUnitPrice());
            order.addItem(item);
        }
        return orders.save(order);
    }

    @Transactional
    public Order changeStatus(Long orderId, OrderStatus newStatus) {
        Order order = orders.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        if (order.getStatus() == OrderStatus.DELIVERED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Order is already " + order.getStatus());
        }
        order.setStatus(newStatus);
        return order;   // no save() needed: Hibernate writes the change when the transaction commits
    }

    @Transactional(readOnly = true)
    public List<Order> findAll() {
        return orders.findAllWithDetails();
    }

    @Transactional(readOnly = true)
    public Order findDetail(Long id) {
        return orders.findDetailById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
    }
}