package com.example.bookstore.controllers;

import com.example.bookstore.models.Book;
import com.example.bookstore.repositories.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    
    @Autowired
    private BookRepository bookRepository;
    
    // Внутренний класс для элемента корзины
    public static class CartItem {
        private Book book;
        private int quantity;
        
        public CartItem() {}
        
        public CartItem(Book book, int quantity) {
            this.book = book;
            this.quantity = quantity;
        }
        
        public Book getBook() { return book; }
        public void setBook(Book book) { this.book = book; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
        
        public double getTotalPrice() {
            return book.getPrice() * quantity;
        }
    }
    
    // Получить корзину из сессии
    private List<CartItem> getCart(HttpSession session) {
        @SuppressWarnings("unchecked")
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }
    
    // 1. Добавить в корзину
    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addToCart(
            @RequestParam Long bookId,
            @RequestParam(defaultValue = "1") int quantity,
            HttpSession session) {
        
        Book book = bookRepository.findById(bookId).orElse(null);
        if (book == null) {
            return ResponseEntity.notFound().build();
        }
        
        if (book.getStock() < quantity) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Not enough stock");
            response.put("available", book.getStock());
            return ResponseEntity.badRequest().body(response);
        }
        
        List<CartItem> cart = getCart(session);
        
        // Проверить, есть ли уже книга в корзине
        boolean found = false;
        for (CartItem item : cart) {
            if (item.getBook().getId().equals(bookId)) {
                item.setQuantity(item.getQuantity() + quantity);
                found = true;
                break;
            }
        }
        
        // Если не нашли, добавить новый элемент
        if (!found) {
            cart.add(new CartItem(book, quantity));
        }
        
        session.setAttribute("cart", cart);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Book added to cart");
        response.put("cartSize", cart.size());
        response.put("cart", cart);
        
        return ResponseEntity.ok(response);
    }
    
    // 2. Просмотреть корзину
    @GetMapping
    public ResponseEntity<Map<String, Object>> viewCart(HttpSession session) {
        List<CartItem> cart = getCart(session);
        
        int totalItems = 0;
        double totalPrice = 0.0;
        
        for (CartItem item : cart) {
            totalItems += item.getQuantity();
            totalPrice += item.getTotalPrice();
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("items", cart);
        response.put("totalItems", totalItems);
        response.put("totalPrice", totalPrice);
        
        return ResponseEntity.ok(response);
    }
    
    // 3. Удалить из корзины
    @DeleteMapping("/remove/{bookId}")
    public ResponseEntity<Map<String, Object>> removeFromCart(
            @PathVariable Long bookId,
            HttpSession session) {
        
        List<CartItem> cart = getCart(session);
        cart.removeIf(item -> item.getBook().getId().equals(bookId));
        
        session.setAttribute("cart", cart);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Book removed from cart");
        response.put("cart", cart);
        
        return ResponseEntity.ok(response);
    }
    
    // 4. Очистить корзину
    @DeleteMapping("/clear")
    public ResponseEntity<Map<String, Object>> clearCart(HttpSession session) {
        session.removeAttribute("cart");
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Cart cleared");
        
        return ResponseEntity.ok(response);
    }
    
    // 5. Обновить количество
    @PutMapping("/update")
    public ResponseEntity<Map<String, Object>> updateQuantity(
            @RequestParam Long bookId,
            @RequestParam int quantity,
            HttpSession session) {
        
        if (quantity <= 0) {
            return removeFromCart(bookId, session);
        }
        
        List<CartItem> cart = getCart(session);
        
        for (CartItem item : cart) {
            if (item.getBook().getId().equals(bookId)) {
                // Проверить наличие на складе
                if (item.getBook().getStock() < quantity) {
                    Map<String, Object> response = new HashMap<>();
                    response.put("error", "Not enough stock");
                    response.put("available", item.getBook().getStock());
                    return ResponseEntity.badRequest().body(response);
                }
                
                item.setQuantity(quantity);
                session.setAttribute("cart", cart);
                
                Map<String, Object> response = new HashMap<>();
                response.put("message", "Quantity updated");
                response.put("cart", cart);
                
                return ResponseEntity.ok(response);
            }
        }
        
        return ResponseEntity.notFound().build();
    }
}