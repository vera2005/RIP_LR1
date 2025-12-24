package com.example.bookstore.controllers;

import com.example.bookstore.models.Category;
import com.example.bookstore.repositories.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    // 1. GET: Получить все категории
    @GetMapping
    public ResponseEntity<List<Category>> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        return ResponseEntity.ok(categories);
    }
    
    // 2. GET: Получить категорию по ID
    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoryById(@PathVariable Long id) {
        Optional<Category> category = categoryRepository.findById(id);
        return category.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
    }
    
    // 3. POST: Создать категорию
    @PostMapping
    public ResponseEntity<Category> createCategory(@RequestBody Category category) {
        // Убедимся, что ID не установлен
        category.setId(null);
        
        Category savedCategory = categoryRepository.save(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCategory);
    }
    
    // 4. PUT: Обновить категорию по ID
    @PutMapping("/{id}")
    public ResponseEntity<Category> updateCategory(@PathVariable Long id, @RequestBody Category categoryDetails) {
        Optional<Category> categoryOptional = categoryRepository.findById(id);
        
        if (categoryOptional.isPresent()) {
            Category category = categoryOptional.get();
            
            // Обновляем поля (при PUT должны передаваться все обязательные поля)
            if (categoryDetails.getName() != null && !categoryDetails.getName().isEmpty()) {
                category.setName(categoryDetails.getName());
            } else {
                // Если имя не передано, оставляем старое
                category.setName(category.getName());
            }
            
            if (categoryDetails.getDescription() != null) {
                category.setDescription(categoryDetails.getDescription());
            } else {
                category.setDescription(category.getDescription());
            }
            
            Category updatedCategory = categoryRepository.save(category);
            return ResponseEntity.ok(updatedCategory);
        }
        
        return ResponseEntity.notFound().build();
    }
    
    // 5. DELETE: Удалить категорию по ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        if (categoryRepository.existsById(id)) {
            // Проверим, есть ли книги в этой категории
            Category category = categoryRepository.findById(id).orElse(null);
            if (category != null && category.getBooks() != null && !category.getBooks().isEmpty()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                    .header("Error", "Cannot delete category with books")
                    .build();
            }
            
            categoryRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    // 6. GET: Получить книги по категории
    @GetMapping("/{id}/books")
    public ResponseEntity<?> getBooksByCategory(@PathVariable Long id) {
        Optional<Category> category = categoryRepository.findById(id);
        if (category.isPresent()) {
            return ResponseEntity.ok(category.get().getBooks());
        }
        return ResponseEntity.notFound().build();
    }
}