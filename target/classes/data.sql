-- Вставка категорий (БЕЗ указания ID)
INSERT INTO categories (name, description) VALUES 
('Фантастика', 'Научная фантастика и фэнтези'),
('Детектив', 'Детективные романы'),
('Роман', 'Художественная литература'),
('Научная', 'Научно-популярная литература'),
('Программирование', 'Книги по программированию');

-- Вставка пользователей (БЕЗ указания ID)
INSERT INTO users (username, password, email, role) VALUES 
('admin', 'admin123', 'admin@bookstore.com', 'ADMIN'),
('user1', 'password1', 'user1@example.com', 'USER'),
('user2', 'password2', 'user2@example.com', 'USER');

-- Вставка книг (БЕЗ указания ID, используем подзапросы для категорий)
INSERT INTO books (title, author, isbn, price, stock, category_id) VALUES 
('Властелин колец', 'Дж. Р. Р. Толкин', '978-5-17-080676-4', 999.99, 10, (SELECT id FROM categories WHERE name='Фантастика')),
('1984', 'Джордж Оруэлл', '978-5-17-080687-0', 499.50, 5, (SELECT id FROM categories WHERE name='Фантастика')),
('Убийство в Восточном экспрессе', 'Агата Кристи', '978-5-699-95474-5', 350.00, 7, (SELECT id FROM categories WHERE name='Детектив')),
('Гордость и предубеждение', 'Джейн Остин', '978-5-389-21499-3', 299.99, 3, (SELECT id FROM categories WHERE name='Роман')),
('Гарри Поттер и философский камень', 'Дж. К. Роулинг', '978-5-389-07435-4', 599.00, 15, (SELECT id FROM categories WHERE name='Фантастика')),
('Краткая история времени', 'Стивен Хокинг', '978-5-17-078425-4', 450.00, 8, (SELECT id FROM categories WHERE name='Научная')),
('Java: Полное руководство', 'Герберт Шилдт', '978-5-8459-2073-2', 1200.00, 6, (SELECT id FROM categories WHERE name='Программирование')),
('Чистый код', 'Роберт Мартин', '978-5-4461-1131-9', 899.99, 12, (SELECT id FROM categories WHERE name='Программирование'));