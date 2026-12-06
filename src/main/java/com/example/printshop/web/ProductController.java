package com.example.printshop.web;

import com.example.printshop.model.Customer;
import com.example.printshop.model.Product;
import com.example.printshop.service.CustomerService;
import com.example.printshop.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("products", productService.findAll());
        return "products/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("product", new Product());
        return form(model, "/products", "New product");
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.findById(id));
        return form(model, "/products/" + id, "Edit product");
    }

    @PostMapping
    public String create(@Valid @ModelAttribute Product product, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return form(model, "/products", "New product");
        }
        productService.create(product);
        redirect.addFlashAttribute("message", "Product saved");
        return "redirect:/products";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute Product product,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return form(model, "/products/" + id, "Edit product");
        }
        productService.update(id, product);
        redirect.addFlashAttribute("message", "Product updated");
        return "redirect:/products";
    }

    private String form(Model model, String action, String title) {
        model.addAttribute("action", action);
        model.addAttribute("title", title);
        return "products/form";
    }
}
