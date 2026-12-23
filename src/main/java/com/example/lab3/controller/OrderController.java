package com.example.lab3.controller;

import com.example.lab3.dto.OrderDto;
import com.example.lab3.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService service;
    public OrderController(OrderService service) { this.service = service; }
    @PostMapping
    public ResponseEntity<OrderDto> create(@Valid @RequestBody OrderDto dto) {
        OrderDto created = service.create(dto);
        return ResponseEntity.created(URI.create("/api/orders/" + created.id())).body(created);
    }
    @GetMapping("/{id}")
    public ResponseEntity<OrderDto> get(@PathVariable Long id) { return ResponseEntity.ok(service.getById(id)); }
}
