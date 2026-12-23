package com.example.lab3.service;

import com.example.lab3.dto.*;
import com.example.lab3.model.Order;
import com.example.lab3.model.OrderItem;
import com.example.lab3.model.Product;
import com.example.lab3.repository.OrderRepository;
import com.example.lab3.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class OrderService {
    private final OrderRepository orderRepo;
    private final ProductRepository productRepo;
    public OrderService(OrderRepository orderRepo, ProductRepository productRepo) {
        this.orderRepo = orderRepo; this.productRepo = productRepo;
    }
    @Transactional
    public OrderDto create(OrderDto dto) {
        Order order = new Order();
        order.setOrderDate(dto.orderDate() == null ? LocalDateTime.now() : dto.orderDate());
        for (OrderItemDto item : dto.items()) {
            Product product = productRepo.findById(item.productId()).orElseThrow(
                () -> new EntityNotFoundException("Produit introuvable : " + item.productId()));
            order.addItem(new OrderItem(null, product, item.quantity(), order));
        }
        return toDto(orderRepo.saveAndFlush(order));
    }
    public OrderDto getById(Long id) {
        return toDto(orderRepo.findById(id).orElseThrow(() -> new EntityNotFoundException("Commande introuvable : " + id)));
    }
    private OrderDto toDto(Order o) {
        return new OrderDto(o.getId(), o.getOrderDate(), o.getItems().stream()
                .map(i -> new OrderItemDto(i.getId(), i.getProduct().getId(), i.getQuantity())).toList());
    }
}
