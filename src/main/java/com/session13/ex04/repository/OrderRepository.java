package com.session13.ex04.repository;

import com.session13.ex04.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    @Query("SELECT o FROM Order o WHERE o.status = 'PENDING' AND o.expiredAt < CURRENT_TIMESTAMP")
    List<Order> findExpiredOrders();
}