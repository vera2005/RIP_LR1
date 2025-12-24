package com.example.bookstore.repositories;

import com.example.bookstore.models.Book;
import com.example.bookstore.models.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    
    // Поиск по автору (обязательный)
    List<Book> findByAuthorContainingIgnoreCase(String author);
    
    // Поиск по названию (опция)
    List<Book> findByTitleContainingIgnoreCase(String title);
    
    // Фильтр по категории (обязательный)
    List<Book> findByCategory(Category category);
    
    // Для пагинации (опция)
    Page<Book> findAll(Pageable pageable);
}