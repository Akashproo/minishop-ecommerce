package com.minishop;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;


@RestController
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/orders")
    public Order placeOrder(@RequestBody OrderRequest request, HttpSession session) {
        return orderService.placeOrder(request, requireUser(session));
    }

    @GetMapping("/orders")
    public Iterable<Order> getAllOrders(HttpSession session) {
        if ("ADMIN".equals(session.getAttribute("userRole"))) return orderService.getAllOrders();
        return orderService.getOrdersForUser(requireUser(session));
    }
    @GetMapping("/orders/{id}")
    public Order getOrder(@PathVariable Integer id, HttpSession session) {
        Order order = orderService.getOrder(id);
        requireOrderAccess(order, session);
        return order;
    }
    @GetMapping("/orders/{id}/items")
    public List<OrderItem> getOrderItems(@PathVariable Integer id, HttpSession session) {
        requireOrderAccess(orderService.getOrder(id), session);
        return orderService.getOrderItems(id);
    }

    @PutMapping("/orders/{id}/status")
    public Order updateOrderStatus(@PathVariable Integer id, @RequestBody String status, HttpSession session) {
        requireAdmin(session);
        status = status.replace("\"", "");
        return orderService.updateOrderStatus(id, status);
    }

    @DeleteMapping("/orders/{id}")
    public void deleteOrder(@PathVariable Integer id, HttpSession session) {
        requireAdmin(session);
        orderService.deleteOrder(id);
    }

    private void requireAdmin(HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator access required.");
        }
    }

    private Integer requireUser(HttpSession session) {
        Object userId = session.getAttribute("userId");
        if (!(userId instanceof Integer id)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in to place or view orders.");
        }
        return id;
    }

    private void requireOrderAccess(Order order, HttpSession session) {
        if ("ADMIN".equals(session.getAttribute("userRole"))) return;
        Integer userId = requireUser(session);
        if (order.userId == null || !order.userId.equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot access this order.");
        }
    }
}
