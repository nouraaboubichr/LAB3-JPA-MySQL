package com.example.lab3.controller;

import com.example.lab3.dto.CategoryDto;
import com.example.lab3.dto.ProductDto;
import com.example.lab3.service.CategoryService;
import com.example.lab3.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService service;
    private final ProductService productService;
    public CategoryController(CategoryService service, ProductService productService) {
        this.service = service; this.productService = productService;
    }
    @PostMapping
    public ResponseEntity<CategoryDto> create(@Valid @RequestBody CategoryDto dto) {
        CategoryDto created = service.create(dto);
        return ResponseEntity.created(URI.create("/api/categories/" + created.id())).body(created);
    }
    @GetMapping("/{id}")
    public ResponseEntity<CategoryDto> get(@PathVariable Long id) { return ResponseEntity.ok(service.getById(id)); }
    @GetMapping
    public List<CategoryDto> list() { return service.findAll(); }
    @GetMapping("/{id}/products")
    public List<ProductDto> products(@PathVariable Long id) { return productService.byCategory(id); }
}
