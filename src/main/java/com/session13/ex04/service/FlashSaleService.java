package com.session13.ex04.service;

import com.session13.ex04.entity.Order;
import com.session13.ex04.entity.Product;
import com.session13.ex04.repository.OrderRepository;
import com.session13.ex04.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FlashSaleService {
    private final ProductRepository productRepo;
    private final OrderRepository orderRepo;

    @Transactional
    public String buy(Long productId){
        try{
            Product product = productRepo.findById(productId).orElseThrow(()-> new RuntimeException("Product not found"));
            if(product.getStock()<=0){
                return "Out of stock";
            }
            product.setStock(product.getStock()-1);

            Order order = new Order();
            order.setProductId(productId);
            orderRepo.save(order);
            return "Purchase successful";
        }catch (Exception e){
            return "Purchase failed: " + e.getMessage();
        }
    }
}
