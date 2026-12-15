package com.minishop;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        ProductRepository productRepository) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public Order placeOrder(OrderRequest request, Integer userId) {
        if (request == null || request.items == null || request.items.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "An order must contain at least one product.");
        }
        if (isBlank(request.buyerName) || isBlank(request.buyerEmail)
                || isBlank(request.buyerPhone) || isBlank(request.deliveryAddress)
                || isBlank(request.deliveryCity) || isBlank(request.deliveryState)
                || isBlank(request.deliveryPostalCode)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Complete all required delivery details.");
        }

        String paymentMethod = request.paymentMethod == null
                ? "COD"
                : request.paymentMethod.trim().toUpperCase();

        // No payment gateway is integrated yet, so never record a demo payment as collected.
        if (!"COD".equals(paymentMethod)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unsupported payment method."
            );
        }

        int total = 0;
        Map<Integer, Integer> requestedQuantities = new HashMap<>();

        for (OrderItem item : request.items) {
            if (item.productId == null || item.quantity <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each order item needs a product and a positive quantity.");
            }
            Product product = productRepository.findById(item.productId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + item.productId));
            requestedQuantities.merge(item.productId, item.quantity, Math::addExact);
            item.price = product.price;
            item.productName = product.name;
            total = Math.addExact(total, Math.multiplyExact(product.price, item.quantity));
        }
        for (Map.Entry<Integer, Integer> entry : requestedQuantities.entrySet()) {
            Product product = productRepository.findById(entry.getKey()).orElseThrow();
            if (product.stockQuantity != null && entry.getValue() > product.stockQuantity) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient stock for " + product.name);
            }
        }

        Order order = new Order();

        order.total = total;
        order.status = "CONFIRMED";
        order.userId = userId;
        order.buyerName = request.buyerName.trim();
        order.buyerEmail = request.buyerEmail.trim();
        order.buyerPhone = request.buyerPhone.trim();
        order.deliveryAddress = request.deliveryAddress.trim();
        order.deliveryCity = request.deliveryCity.trim();
        order.deliveryState = request.deliveryState.trim();
        order.deliveryPostalCode = request.deliveryPostalCode.trim();

        order.paymentMethod = paymentMethod;

        order.paymentStatus = "COD_PENDING";


        Order savedOrder = orderRepository.save(order);

        for (OrderItem item : request.items) {

            item.orderId = savedOrder.id;

            orderItemRepository.save(item);
            Product product = productRepository.findById(item.productId).orElseThrow();
            if (product.stockQuantity != null) {
                product.stockQuantity -= item.quantity;
                productRepository.save(product);
            }
        }

        return savedOrder;
    }

    public Iterable<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public List<Order> getOrdersForUser(Integer userId) {
        return orderRepository.findByUserId(userId);
    }

    public Order getOrder(Integer id) {
        return orderRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order not found"
                        ));
    }

    public List<OrderItem> getOrderItems(Integer orderId) {
        return orderItemRepository.findByOrderId(orderId);
    }
    public Order updateOrderStatus(Integer id, String status) {

        if (status == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Order status is required."
            );
        }

        status = status.trim().toUpperCase();

        if (!List.of("CONFIRMED", "SHIPPED", "DELIVERED").contains(status)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unsupported order status."
            );
        }

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order not found."
                        ));

        String currentStatus = order.status;

        // Allow the current status to remain unchanged.
        if (status.equals(currentStatus)) {
            return order;
        }

        // Allow only the next status in the order flow.
        boolean validTransition =
                ("CONFIRMED".equals(currentStatus)
                        && "SHIPPED".equals(status))
                        || ("SHIPPED".equals(currentStatus)
                        && "DELIVERED".equals(status));

        if (!validTransition) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invalid status flow: " + currentStatus
                            + " -> " + status
                            + ". Follow CONFIRMED -> SHIPPED -> DELIVERED."
            );
        }

        order.status = status;
        return orderRepository.save(order);
    }

    public void deleteOrder(Integer id) {

        orderItemRepository.deleteAll(
                orderItemRepository.findByOrderId(id)
        );

        orderRepository.deleteById(id);
    }
}
