package top.potatohub.ctrip.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import top.potatohub.ctrip.backend.entities.Order;
import top.potatohub.ctrip.backend.mapper.OrderMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class OrderServiceV1 implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Override
    public Order createOrder(Order order) {
        order.setId(UUID.randomUUID().toString());
        order.setStatus("Pending");
        orderMapper.createOrder(order);
        return order;
    }

    @Override
    public Order getOrder(String id, String userId) {
        return orderMapper.getOrderByIdAndUserId(id, userId);
    }

    @Override
    public List<Order> getUserOrders(String userId) {
        return orderMapper.getOrdersByUserId(userId);
    }

    @Override
    public boolean confirmMockPayment(String id, String amount) {
        if (id == null || amount == null) return false;
        Order order = orderMapper.getOrderById(id);
        if (order == null || order.getAmount() == null || order.getAmount().signum() <= 0) return false;
        try {
            if (order.getAmount().compareTo(new BigDecimal(amount)) != 0) return false;
        } catch (NumberFormatException invalidAmount) {
            return false;
        }
        // A duplicate success notification is harmless, even if two callbacks race.
        if ("Paid".equals(order.getStatus())) return true;
        if (!"Pending".equals(order.getStatus())) return false;
        if (updateStatusForUser(id, order.getUserId(), "Paid")) return true;
        Order current = orderMapper.getOrderById(id);
        return current != null && "Paid".equals(current.getStatus());
    }

    @Override
    public boolean updateStatusForUser(String id, String userId, String status) {
        String expected = "Refunded".equals(status) ? "Paid" : "Pending";
        return orderMapper.updateOrderStatusForUser(id, userId, expected, status) == 1;
    }

    @Override
    public void cancelOrder(String id, String userId) {
        Order order = orderMapper.getOrderByIdAndUserId(id, userId);
        if (order == null) {
            throw new RuntimeException("Order not found");
        }
        
        String status = order.getStatus();
        if ("Pending".equals(status) || "Paid".equals(status)) {
            String next = "Paid".equals(status) ? "Refunded" : "Cancelled";
            if (updateStatusForUser(id, userId, next)) return;
        }
        throw new RuntimeException("Cannot cancel order with status: " + status);
    }
}
