package com.example.printshop.config;

import com.example.printshop.model.AppUser;
import com.example.printshop.model.Customer;
import com.example.printshop.model.Product;
import com.example.printshop.model.Role;
import com.example.printshop.repository.AppUserRepository;
import com.example.printshop.repository.CustomerRepository;
import com.example.printshop.repository.ProductRepository;
import com.example.printshop.service.OrderService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final CustomerRepository customers;
    private final ProductRepository products;
    private final AppUserRepository users;
    private final OrderService orderService;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(CustomerRepository customers, ProductRepository products,
                      AppUserRepository users, OrderService orderService,
                      PasswordEncoder passwordEncoder) {
        this.customers = customers;
        this.products = products;
        this.users = users;
        this.orderService = orderService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        seedShopData();
    }

    private void seedUsers() {
        if (users.count() > 0) {
            return;   // already seeded
        }
        users.save(user("admin", "Admin2026x", Role.ADMIN));
        users.save(user("staff", "Staff2026x", Role.STAFF));
    }

    private AppUser user(String username, String rawPassword, Role role) {
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        return user;
    }

    private void seedShopData() {
        if (customers.count() > 0) {
            return;   // already seeded
        }

        Customer customer = new Customer();
        customer.setName("Marie Tremblay");
        customer.setEmail("marie@acmeretail.example");
        customer.setCompany("Acme Retail");
        customers.save(customer);

        Product banner = product("Vinyl banner (per sq ft)", "13 oz vinyl, hemmed edges", "4.50");
        Product lightbox = product("LED light box panel", "Backlit fabric on aluminum frame", "185.00");
        product("Window decal (per sq ft)", "Cut vinyl, outdoor rated", "6.25");

        orderService.createOrder(customer.getId(), LocalDate.now().plusDays(10), List.of(
                new OrderService.ItemRequest(banner.getId(), 40),
                new OrderService.ItemRequest(lightbox.getId(), 2)));
    }

    private Product product(String name, String description, String price) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setUnitPrice(new BigDecimal(price));
        return products.save(product);
    }
}