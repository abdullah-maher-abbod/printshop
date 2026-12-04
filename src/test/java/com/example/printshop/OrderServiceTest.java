package com.example.printshop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.printshop.model.Customer;
import com.example.printshop.model.Order;
import com.example.printshop.model.OrderStatus;
import com.example.printshop.model.Product;
import com.example.printshop.repository.CustomerRepository;
import com.example.printshop.repository.ProductRepository;
import com.example.printshop.service.OrderService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional   // each test rolls back, so the database stays clean
class OrderServiceTest {

    @Autowired OrderService orderService;
    @Autowired CustomerRepository customers;
    @Autowired ProductRepository products;

    @Test
    void orderTotalIsSumOfLineTotals() {
        Order order = newOrder("12.50", 4);

        assertEquals(new BigDecimal("50.00"), order.getTotal());
        assertEquals(OrderStatus.QUOTE, order.getStatus());
    }

    @Test
    void deliveredOrderCannotChangeStatus() {
        Order order = newOrder("10.00", 1);
        orderService.changeStatus(order.getId(), OrderStatus.DELIVERED);

        assertThrows(IllegalStateException.class,
                () -> orderService.changeStatus(order.getId(), OrderStatus.CANCELLED));
    }

    private Order newOrder(String price, int quantity) {
        Customer customer = new Customer();
        customer.setName("Test Customer");
        customer.setEmail("test-" + System.nanoTime() + "@example.com");
        customers.save(customer);

        Product product = new Product();
        product.setName("Poster");
        product.setUnitPrice(new BigDecimal(price));
        products.save(product);

        return orderService.createOrder(customer.getId(), LocalDate.now().plusDays(5),
                List.of(new OrderService.ItemRequest(product.getId(), quantity)));
    }
}