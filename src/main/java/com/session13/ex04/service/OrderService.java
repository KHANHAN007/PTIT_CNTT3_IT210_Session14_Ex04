package com.session13.ex04.service;

import com.session13.ex04.entity.Order;
import com.session13.ex04.entity.Product;
import com.session13.ex04.repository.OrderRepository;
import com.session13.ex04.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final ProductRepository productRepo;
    private final OrderRepository orderRepo;

    @Transactional
    public String checkout(Long productId, int quantity) {
        try {
            Product product = productRepo.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Không có sản phẩm"));
            if (product.getStock() < quantity) {
                return "Hết hàng";
            }
            product.setStock(product.getStock() - quantity);
            Order order = new Order();
            order.setProductId(productId);
            order.setQuantity(quantity);
            order.setStatus("PENDING");
            order.setExpiredAt(LocalDateTime.now().plusMinutes(15));

            orderRepo.save(order);

            return "Giữ hàng thành công";

        } catch (Exception e) {
            e.printStackTrace();
            return "Hệ thống bận, thử lại";
        }
    }

    @Transactional
    public String confirm(Long orderId) {
        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Không tồn tại"));
        if (order.getExpiredAt().isBefore(LocalDateTime.now())) {
            return "Đơn đã hết hạn";
        }
        order.setStatus("CONFIRMED");
        return "Thanh toán thành công";
    }
}
