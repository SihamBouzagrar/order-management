package com.ecommerce.order_management.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.transaction.Transactional;

import org.springframework.stereotype.Service;

import com.ecommerce.order_management.dto.request.CreateOrderRequest;
import com.ecommerce.order_management.dto.request.response.OrderResponse;
import com.ecommerce.order_management.entity.Order;
import com.ecommerce.order_management.entity.OrderItem;
import com.ecommerce.order_management.entity.Product;
import com.ecommerce.order_management.entity.User;
import com.ecommerce.order_management.exception.ResourceNotFoundException;
import com.ecommerce.order_management.repository.OrderRepository;
import com.ecommerce.order_management.repository.ProductRepository;
import com.ecommerce.order_management.repository.UserRepository;

import lombok.Builder;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@Builder
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderResponse createOrder(CreateOrderRequest req, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Order order = Order.builder()
                .user(user).status(OrderStatus.PENDING)
                .shippingAddress(req.getShippingAddress())
                .build();
        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();
        for (OrderItemRequest itemReq : req.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
            // Verifier le stock disponible
            if (product.getStock() < itemReq.getQuantity()) {
                throw new IllegalArgumentException(
                        "Stock insuffisant pour : " + product.getName());
            }
            // Decrementer le stock atomiquement
            product.setStock(product.getStock() - itemReq.getQuantity());
            productRepository.save(product);
            OrderItem item = OrderItem.builder()
                    .order(order).product(product)
                    .quantity(itemReq.getQuantity())
                    .unitPrice(product.getPrice())
                    .build();
            items.add(item);
            total = total.add(product.getPrice()
                    .multiply(BigDecimal.valueOf(itemReq.getQuantity())));
        }
        order.setItems(items);
        order.setTotalAmount(total);
        return mapToResponse(orderRepository.save(order));
    }
}