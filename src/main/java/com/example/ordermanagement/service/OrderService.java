package com.example.ordermanagement.service;

import com.example.ordermanagement.entity.Order;
import com.example.ordermanagement.entity.User;
import com.example.ordermanagement.repository.OrderRepository;
import com.example.ordermanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private UserRepository userRepository;

    public List<Order> getAllOrders() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User currentUser = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // 检查用户是否是管理员
        boolean isAdmin = currentUser.getRoles().stream()
            .anyMatch(role -> role.getName().equals("ADMIN"));
        
        if (isAdmin) {
            // 管理员可以查看所有订单（已通过@EntityGraph预加载createdBy）
            return orderRepository.findAll();
        } else {
            // 销售只能查看自己的订单（已通过JOIN FETCH预加载createdBy）
            return orderRepository.findByCreatedBy_Username(username);
        }
    }

    public Optional<Order> getOrderById(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User currentUser = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Optional<Order> order = orderRepository.findById(id);
        
        if (order.isPresent()) {
            Order o = order.get();
            // 检查权限：管理员可以查看所有订单，销售只能查看自己的订单
            boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(role -> role.getName().equals("ADMIN"));
            
            if (!isAdmin && !o.getCreatedBy().getUsername().equals(username)) {
                throw new RuntimeException("Access denied: You can only view your own orders");
            }
        }
        
        return order;
    }

    public Order createOrder(Order order) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User currentUser = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // 生成订单号
        if (order.getOrderNumber() == null || order.getOrderNumber().isEmpty()) {
            order.setOrderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        
        // 检查订单号是否已存在
        if (orderRepository.existsByOrderNumber(order.getOrderNumber())) {
            throw new RuntimeException("Order number already exists: " + order.getOrderNumber());
        }
        
        order.setCreatedBy(currentUser);
        order.setOrderDate(LocalDateTime.now());
        
        if (order.getTotalAmount() == null && order.getPrice() != null && order.getQuantity() != null) {
            order.setTotalAmount(order.getPrice().multiply(new java.math.BigDecimal(order.getQuantity())));
        }
        
        return orderRepository.save(order);
    }

    public Order updateOrder(Order order) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User currentUser = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Order existingOrder = orderRepository.findById(order.getId())
            .orElseThrow(() -> new RuntimeException("Order not found"));
        
        // 检查权限：管理员可以修改所有订单，销售只能修改自己的订单
        boolean isAdmin = currentUser.getRoles().stream()
            .anyMatch(role -> role.getName().equals("ADMIN"));
        
        if (!isAdmin && !existingOrder.getCreatedBy().getUsername().equals(username)) {
            throw new RuntimeException("Access denied: You can only modify your own orders");
        }
        
        // 更新订单信息
        existingOrder.setCustomerName(order.getCustomerName());
        existingOrder.setProductName(order.getProductName());
        existingOrder.setQuantity(order.getQuantity());
        existingOrder.setPrice(order.getPrice());
        existingOrder.setStatus(order.getStatus());
        
        if (existingOrder.getPrice() != null && existingOrder.getQuantity() != null) {
            existingOrder.setTotalAmount(existingOrder.getPrice()
                .multiply(new java.math.BigDecimal(existingOrder.getQuantity())));
        }
        
        return orderRepository.save(existingOrder);
    }

    public void deleteOrder(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User currentUser = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Order not found"));
        
        // 检查权限：管理员可以删除所有订单，销售只能删除自己的订单
        boolean isAdmin = currentUser.getRoles().stream()
            .anyMatch(role -> role.getName().equals("ADMIN"));
        
        if (!isAdmin && !order.getCreatedBy().getUsername().equals(username)) {
            throw new RuntimeException("Access denied: You can only delete your own orders");
        }
        
        orderRepository.deleteById(id);
    }
}

