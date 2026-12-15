package com.minishop;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Integer> {
    java.util.List<Order> findByUserId(Integer userId);
}
