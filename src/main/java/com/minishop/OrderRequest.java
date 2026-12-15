
package com.minishop;

import java.util.List;

public class OrderRequest {

    public List<OrderItem> items;

    public String buyerName;
    public String buyerEmail;
    public String buyerPhone;

    public String deliveryAddress;
    public String deliveryCity;
    public String deliveryState;
    public String deliveryPostalCode;

    public String paymentMethod;
}
