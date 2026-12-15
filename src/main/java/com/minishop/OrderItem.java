package com.minishop;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;

    public Integer orderId;

    public Integer productId;

    public String productName;

    public int price;

    public int quantity;

    public OrderItem() {
    }

    public OrderItem(Integer id, Integer orderId, Integer productId,
                     String productName, int price, int quantity) {

        this.id = id;
        this.orderId = orderId;
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
    }
}