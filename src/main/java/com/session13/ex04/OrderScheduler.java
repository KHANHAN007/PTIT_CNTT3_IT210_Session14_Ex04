package com.session13.ex04;

import com.session13.ex04.entity.Order;
import com.session13.ex04.entity.Product;
import com.session13.ex04.repository.OrderRepository;
import com.session13.ex04.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@EnableScheduling
public class OrderScheduler {
    private final OrderRepository orderRepo;
    private final ProductRepository productRepo;

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void releaseExpiredOrders() {
        List<Order> orders = orderRepo.findExpiredOrders();
        for (Order o : orders) {
            try {
                Product p = productRepo.findById(o.getProductId()).orElse(null);
                if (p != null) {
                    p.setStock(p.getStock() + o.getQuantity());
                }

                o.setStatus("CANCELLED");

            } catch (Exception e) {
                System.out.println("Lỗi khi hoàn kho: " + e.getMessage());
            }
        }
    }
}