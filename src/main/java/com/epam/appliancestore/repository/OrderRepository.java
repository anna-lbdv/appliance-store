package com.epam.appliancestore.repository;

import com.epam.appliancestore.entity.Order;
import com.epam.appliancestore.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser_Id(Long userId);
    List<Order> findByStatus(OrderStatus status);
}
