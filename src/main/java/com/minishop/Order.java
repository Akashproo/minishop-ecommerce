
package com.minishop;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Integer id;

    public int total;
    public String status;
    public Integer userId;

    public String buyerName;
    public String buyerEmail;
    public String buyerPhone;

    public String deliveryAddress;
    public String deliveryCity;
    public String deliveryState;
    public String deliveryPostalCode;

    public String paymentMethod;
    public String paymentStatus;

    public Order() {}

    public Order(Integer id, int total, String status) {
        this.id = id;
        this.total = total;
        this.status = status;
    }
}
