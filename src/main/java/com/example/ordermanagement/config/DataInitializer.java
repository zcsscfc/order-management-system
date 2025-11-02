package com.example.ordermanagement.config;

import com.example.ordermanagement.entity.Order;
import com.example.ordermanagement.entity.Role;
import com.example.ordermanagement.entity.User;
import com.example.ordermanagement.repository.OrderRepository;
import com.example.ordermanagement.repository.RoleRepository;
import com.example.ordermanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashSet;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // 初始化角色
        if (roleRepository.count() == 0) {
            Role adminRole = new Role("ADMIN", "管理员角色，可以访问所有模块");
            Role salesRole = new Role("SALES", "销售角色，只能查看订单管理模块");
            roleRepository.save(adminRole);
            roleRepository.save(salesRole);
        }

        // 初始化用户
        if (userRepository.count() == 0) {
            Role adminRole = roleRepository.findByName("ADMIN").orElseThrow();
            Role salesRole = roleRepository.findByName("SALES").orElseThrow();

            // 创建管理员用户
            User admin = new User("admin", passwordEncoder.encode("admin123"), "管理员");
            admin.addRole(adminRole);
            userRepository.save(admin);

            // 创建销售用户
            User sales = new User("sales", passwordEncoder.encode("sales123"), "销售员");
            sales.addRole(salesRole);
            userRepository.save(sales);

            // 创建一些示例订单
            Order order1 = new Order();
            order1.setOrderNumber("ORD-000001");
            order1.setCustomerName("张三");
            order1.setProductName("笔记本电脑");
            order1.setQuantity(2);
            order1.setPrice(new BigDecimal("5999.00"));
            order1.setTotalAmount(new BigDecimal("11998.00"));
            order1.setStatus(Order.OrderStatus.CONFIRMED);
            order1.setCreatedBy(sales);
            orderRepository.save(order1);

            Order order2 = new Order();
            order2.setOrderNumber("ORD-000002");
            order2.setCustomerName("李四");
            order2.setProductName("手机");
            order2.setQuantity(1);
            order2.setPrice(new BigDecimal("3999.00"));
            order2.setTotalAmount(new BigDecimal("3999.00"));
            order2.setStatus(Order.OrderStatus.PENDING);
            order2.setCreatedBy(sales);
            orderRepository.save(order2);
        }
    }
}

