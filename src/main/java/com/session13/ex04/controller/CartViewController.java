package com.session13.ex04.controller;

import com.session13.ex04.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartViewController {
    private final OrderService service;

    @GetMapping
    public String viewCart() {
        return "cart";
    }

    @PostMapping("/checkout")
    public String checkout(@RequestParam Long productId,
                           @RequestParam int quantity,
                           Model model) {

        String result = service.checkout(productId, quantity);
        model.addAttribute("message", result);

        return "result";
    }

    @PostMapping("/confirm")
    public String confirm(@RequestParam Long orderId, Model model) {
        String result = service.confirm(orderId);
        model.addAttribute("message", result);
        return "result";
    }
}