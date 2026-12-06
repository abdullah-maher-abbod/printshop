package com.example.printshop.web;

import com.example.printshop.model.Customer;
import com.example.printshop.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("customers", customerService.search(q));
        model.addAttribute("q", q);
        return "customers/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("customer", new Customer());
        return form(model, "/customers", "New customer");
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("customer", customerService.findById(id));
        return form(model, "/customers/" + id, "Edit customer");
    }

    @PostMapping
    public String create(@Valid @ModelAttribute Customer customer, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return form(model, "/customers", "New customer");
        }
        try {
            customerService.create(customer);
        } catch (IllegalArgumentException e) {
            result.rejectValue("email", "duplicate", e.getMessage());
            return form(model, "/customers", "New customer");
        }
        redirect.addFlashAttribute("message", "Customer saved");
        return "redirect:/customers";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute Customer customer,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return form(model, "/customers/" + id, "Edit customer");
        }
        try {
            customerService.update(id, customer);
        } catch (IllegalArgumentException e) {
            result.rejectValue("email", "duplicate", e.getMessage());
            return form(model, "/customers/" + id, "Edit customer");
        }
        redirect.addFlashAttribute("message", "Customer updated");
        return "redirect:/customers";
    }

    private String form(Model model, String action, String title) {
        model.addAttribute("action", action);
        model.addAttribute("title", title);
        return "customers/form";
    }
}