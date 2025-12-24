package com.example.bookstore.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class HomeController {
    
    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> home() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Bookstore API is running");
        response.put("endpoints", new HashMap<String, String>() {{
            put("books", "/api/books");
            put("categories", "/api/categories");
            put("cart", "/api/cart");
            put("h2-console", "/h2-console");
        }});
        return ResponseEntity.ok(response);
    }
}