package com.ecommerce.order_management.repository;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ecommerce.order_management.entity.Order;
import com.ecommerce.order_management.entity.OrderStatus;
import com.ecommerce.order_management.entity.User;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
List<Order> findByUserOrderByCreatedAtDesc(User user);
List<Order> findByStatus(OrderStatus status);
@Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :start AND :end")
List<Order> findByDateRange(@Param("start") LocalDateTime start,
@Param("end") LocalDateTime end);
}