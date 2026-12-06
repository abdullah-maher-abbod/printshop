package com.example.printshop.web;


import com.example.printshop.model.Customer;
import com.example.printshop.model.Order;
import com.example.printshop.model.OrderStatus;
import com.example.printshop.service.CustomerService;
import com.example.printshop.service.OrderService;
import com.example.printshop.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;


@Controller
    @RequestMapping("/orders")
    public class OrderController {

        private final OrderService orderService;
        private final CustomerService customerService;
        private final ProductService productService;

        public OrderController(OrderService orderService, CustomerService customerService,
                               ProductService productService) {
            this.orderService = orderService;
            this.customerService = customerService;
            this.productService = productService;
        }

        @GetMapping
        public String list(Model model) {
            model.addAttribute("orders", orderService.findAll());
            return "orders/list";
        }

        @GetMapping("/new")
        public String newForm(Model model) {
            model.addAttribute("customers", customerService.search(null));
            model.addAttribute("products", productService.findActive());
            return "orders/new";
        }

        @PostMapping
        public String create(@ModelAttribute OrderForm form, RedirectAttributes redirect) {
            List<OrderService.ItemRequest> items = new ArrayList<>();
            for (int i = 0; i < form.getProductIds().size(); i++) {
                Long productId = form.getProductIds().get(i);
                Integer quantity = form.getQuantities().get(i);
                if (productId != null && quantity != null && quantity > 0) {
                    items.add(new OrderService.ItemRequest(productId, quantity));
                }
            }
            try {
                Order order = orderService.createOrder(form.getCustomerId(), form.getDueDate(), items);
                redirect.addFlashAttribute("message", "Order #" + order.getId() + " created");
                return "redirect:/orders/" + order.getId();
            } catch (IllegalArgumentException e) {
                redirect.addFlashAttribute("error", e.getMessage());
                return "redirect:/orders/new";
            }
        }

        @GetMapping("/{id}")
        public String detail(@PathVariable Long id, Model model) {
            model.addAttribute("order", orderService.findDetail(id));
            model.addAttribute("statuses", OrderStatus.values());
            return "orders/detail";
        }

        @PostMapping("/{id}/status")
        public String changeStatus(@PathVariable Long id, @RequestParam OrderStatus status,
                                   RedirectAttributes redirect) {
            try {
                orderService.changeStatus(id, status);
                redirect.addFlashAttribute("message", "Status changed to " + status);
            } catch (IllegalStateException e) {
                redirect.addFlashAttribute("error", e.getMessage());
            }
            return "redirect:/orders/" + id;
        }
    }

