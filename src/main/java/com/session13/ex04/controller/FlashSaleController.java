package com.session13.ex04.controller;

import com.session13.ex04.service.FlashSaleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/flash-sale")
@RequiredArgsConstructor
public class FlashSaleController {
    private final FlashSaleService service;
    @GetMapping
    public String showForm() {
        return "flash-sale";
    }

    @PostMapping("/buy")
    public String buy(@RequestParam Long productId, Model model) {
        String result = service.buy(productId);
        model.addAttribute("message", result);
        return "result";
    }
}