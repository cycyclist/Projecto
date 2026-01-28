-- Файл: docker/sql/init.sql
-- Этот файл выполнится автоматически при первом запуске контейнера MySQL

-- Убедимся, что используем правильную базу данных
USE bikes_db;

-- Таблица велосипедов
CREATE TABLE bicycles (
    id INT PRIMARY KEY AUTO_INCREMENT,
    manufacturer VARCHAR(100) NOT NULL,
    model VARCHAR(100) NOT NULL,
    year INT,
    type VARCHAR(50),
    price DECIMAL(10, 2),
    in_stock BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Тестовые данные (только если таблица пустая)
INSERT INTO bicycles (manufacturer, model, year, type, price, in_stock) VALUES
('Trek', 'Domane AL 2', 2023, 'road', 899.99, TRUE),
('Giant', 'Talon 29', 2023, 'mountain', 649.99, TRUE),
('Specialized', 'Sirrus X 3.0', 2023, 'hybrid', 950.00, TRUE),
('Cannondale', 'Topstone 4', 2023, 'gravel', 1300.00, TRUE),
('Scott', 'Addict 20', 2023, 'road', 3500.00, FALSE);

-- Проверяем создание
SELECT CONCAT('Table created with ', COUNT(*), ' records') as status FROM bicycles;