package com.example.finance_app.service;

import com.example.finance_app.model.Transaction;
import com.example.finance_app.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

// Указывает, что этот класс является сервисом. Spring Boot автоматически создает экземпляр этого класса и управляет его жизненным циклом.
// Это часть механизма Dependency Injection (внедрение зависимостей) в Spring.
@Service
public class TransactionService {
	/**
	 *Аннотация, которая автоматически внедряет (инжектирует) зависимость TransactionRepository в сервис. 
	 *Это позволяет использовать методы репозитория без явного создания его экземпляра.
	 *Spring Boot автоматически создает экземпляр TransactionRepository и передает его в сервис.
	 */
    @Autowired
    private TransactionRepository repository;
    
    public TransactionService(TransactionRepository repository) {
        this.repository = repository;
    }

    public List<Transaction> getAllTransactions() {
        return repository.findAll();
    }

    public Transaction addTransaction(Transaction transaction) {
        return repository.save(transaction);
    }

    public double getTotalIncome() {
    	 return repository.findByType(Transaction.TransactionType.INCOME)
                 .stream()
                 .mapToDouble(Transaction::getAmount)
                 .sum();
    }


    public double getTotalExpenses() {
        return repository.findByType(Transaction.TransactionType.EXPENSE)
                       .stream()
                       .mapToDouble(Transaction::getAmount)
                       .sum();
    }
    
    public double getTotalAmount() {
        return repository.findAll().stream()
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

	public List<Transaction> getTransactionsByType(Transaction.TransactionType type) {
		return repository.findByType(type);
	}

	public List<Transaction> getTransactionsByCategory(String category) {
		return repository.findByCategory(category);
	}

	public List<Transaction> getTransactionsByPeriod(LocalDate startDate, LocalDate endDate) {
		return repository.findByDateBetween(startDate, endDate);
	}
	
}
