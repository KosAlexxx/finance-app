package com.example.finance_app.repository;

import com.example.finance_app.model.Transaction; // Импорт класса Transaction, который представляет сущность (entity). Этот класс отображается на таблицы в базе данных
import com.example.finance_app.model.Transaction.TransactionType;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository; // Предоставляет готовые методы для работы с базой данных.
import java.time.LocalDate;

/**
 * Репозиторий, который предоставляет доступ к данным в базе данных. Репозиторий отвечает за взаимодействие с базой данных.
 * JpaRepository - это интерфейс из Spring Data JPA, который предоставляет множество готовых методов для работы с базой данных.
 * При расширении интерфейса (extends), не нуужно писать реализацию этих методов - Spring DATA JPA сделает это за вас.
 * Transaction, Long тип первичного ключа из класса Transaction, т.е. его id.
 * Основные CRUD-методы:
    save(entity): Сохраняет сущность в базе данных (создает новую запись или обновляет существующую).
    findById(id): Находит сущность по её идентификатору (primary key).
    findAll(): Возвращает список всех сущностей.
    deleteById(id): Удаляет сущность по её идентификатору.
    delete(entity): Удаляет сущность.
 */
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
	List<Transaction> findByType(TransactionType type); // Найти все транзакции по типу
	List<Transaction> findByCategory(String category); // Найти все транзакции по категории
	List<Transaction> findByDateBetween(LocalDate startDate, LocalDate endDate); // Найти все транзакции в периоде
}
