package com.example.bookstore.controllers;

import com.example.bookstore.models.Book;
import com.example.bookstore.models.Category;
import com.example.bookstore.repositories.BookRepository;
import com.example.bookstore.repositories.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/books")
public class BookController {
    
    @Autowired
    private BookRepository bookRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    // 1. GET: Получить все книги
    @GetMapping
    public ResponseEntity<List<Book>> getAllBooks() {
        List<Book> books = bookRepository.findAll();
        return ResponseEntity.ok(books);
    }
    
    // 2. GET: Получить книгу по ID
    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable Long id) {
        Optional<Book> book = bookRepository.findById(id);
        return book.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }
    
    // 3. POST: Создать новую книгу
    @PostMapping
    public ResponseEntity<Book> createBook(@RequestBody Book book) {
        // Убедимся, что ID не установлен (чтобы не было конфликтов)
        book.setId(null);
        
        // Проверим существование категории
        if (book.getCategory() != null && book.getCategory().getId() != null) {
            Category category = categoryRepository.findById(book.getCategory().getId()).orElse(null);
            if (category == null) {
                return ResponseEntity.badRequest().build();
            }
            book.setCategory(category);
        }
        
        Book savedBook = bookRepository.save(book);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedBook);
    }
    
    // 4. PUT: Обновить книгу по ID
    @PutMapping("/{id}")
    public ResponseEntity<Book> updateBook(@PathVariable Long id, @RequestBody Book bookDetails) {
        Optional<Book> bookOptional = bookRepository.findById(id);
        
        if (bookOptional.isPresent()) {
            Book book = bookOptional.get();
            
            // ВАЖНО: При PUT должны передаваться ВСЕ поля или сохранять старые
            // Если какое-то поле не передано, используем старое значение
            
            if (bookDetails.getTitle() != null && !bookDetails.getTitle().isEmpty()) {
                book.setTitle(bookDetails.getTitle());
            }
            if (bookDetails.getAuthor() != null && !bookDetails.getAuthor().isEmpty()) {
                book.setAuthor(bookDetails.getAuthor());
            }
            if (bookDetails.getIsbn() != null && !bookDetails.getIsbn().isEmpty()) {
                book.setIsbn(bookDetails.getIsbn());
            }
            if (bookDetails.getPrice() != null) {
                book.setPrice(bookDetails.getPrice());
            }
            if (bookDetails.getStock() != null) {
                book.setStock(bookDetails.getStock());
            }
            
            // Обновляем категорию если передана
            if (bookDetails.getCategory() != null && bookDetails.getCategory().getId() != null) {
                Category category = categoryRepository.findById(bookDetails.getCategory().getId()).orElse(null);
                if (category != null) {
                    book.setCategory(category);
                }
            }
            
            Book updatedBook = bookRepository.save(book);
            return ResponseEntity.ok(updatedBook);
        }
        
        return ResponseEntity.notFound().build();
    }
    
    // 5. DELETE: Удалить книгу по ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        if (bookRepository.existsById(id)) {
            bookRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    // 6. GET: Поиск книг по автору
    @GetMapping("/search/author")
    public ResponseEntity<List<Book>> searchByAuthor(@RequestParam String author) {
        List<Book> books = bookRepository.findByAuthorContainingIgnoreCase(author);
        return ResponseEntity.ok(books);
    }
    
    // 7. GET: Поиск книг по названию
    @GetMapping("/search/title")
    public ResponseEntity<List<Book>> searchByTitle(@RequestParam String title) {
        List<Book> books = bookRepository.findByTitleContainingIgnoreCase(title);
        return ResponseEntity.ok(books);
    }
    
    // 8. GET: Фильтр по категории
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<Book>> getBooksByCategory(@PathVariable Long categoryId) {
        Optional<Category> category = categoryRepository.findById(categoryId);
        if (category.isPresent()) {
            List<Book> books = bookRepository.findByCategory(category.get());
            return ResponseEntity.ok(books);
        }
        return ResponseEntity.notFound().build();
    }
    
    // 9. GET: Пагинация
    @GetMapping("/page")
    public ResponseEntity<Page<Book>> getBooksWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Book> booksPage = bookRepository.findAll(pageable);
        return ResponseEntity.ok(booksPage);
    }
    
    // 10. PATCH: Частичное обновление книги
    @PatchMapping("/{id}")
    public ResponseEntity<Book> patchBook(@PathVariable Long id, @RequestBody Book bookDetails) {
        Optional<Book> bookOptional = bookRepository.findById(id);
        
        if (bookOptional.isPresent()) {
            Book book = bookOptional.get();
            
            // Обновляем только переданные поля (можно передавать только те, что нужно изменить)
            if (bookDetails.getTitle() != null && !bookDetails.getTitle().isEmpty()) {
                book.setTitle(bookDetails.getTitle());
            }
            if (bookDetails.getAuthor() != null && !bookDetails.getAuthor().isEmpty()) {
                book.setAuthor(bookDetails.getAuthor());
            }
            if (bookDetails.getIsbn() != null && !bookDetails.getIsbn().isEmpty()) {
                book.setIsbn(bookDetails.getIsbn());
            }
            if (bookDetails.getPrice() != null) {
                book.setPrice(bookDetails.getPrice());
            }
            if (bookDetails.getStock() != null) {
                book.setStock(bookDetails.getStock());
            }
            
            Book updatedBook = bookRepository.save(book);
            return ResponseEntity.ok(updatedBook);
        }
        
        return ResponseEntity.notFound().build();
    }
}