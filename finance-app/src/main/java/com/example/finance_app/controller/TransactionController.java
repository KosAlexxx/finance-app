package com.example.finance_app.controller;

import com.example.finance_app.dto.TransactionDateRequest;
import com.example.finance_app.dto.TransactionResponse;
import com.example.finance_app.model.Transaction;
import com.example.finance_app.service.TransactionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
//import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

@RestController // Указывает, что этот класс является контроллером, который обрабатывает
				// HTTP-запросы и возвращает данные в формате JSON (или XML). Это комбинация
				// аннотаций @Controller и @ResponseBody.
@RequestMapping("/api/transactions") // Задает базовый путь для всех методов контроллера. Например, все запросы будут
										// начинаться с /transactions. /api для лучшей структуры API
public class TransactionController {
	// Аннотация, которая автоматически внедряет (инжектирует) зависимость
	// TransactionService в контроллер. Это часть механизма Dependency Injection в
	// Spring.
	// Spring Boot автоматически создает экземпляр TransactionService и передает его
	// в контроллер.
    // @Autowired
	private final TransactionService service;

	// Рекомендуемый способ инъекции через конструктор
	public TransactionController(TransactionService service) {
		this.service = service;
	}
	
	/**
	 * Вызывает метод getTotalAmount() из сервиса TransactionService, который
	 * возвращает сумму всех транзакций (и доходов, и расходов).
	 * 
	 * @return Возвращает число (общая сумма) в формате JSON.
	 */
	@GetMapping("/total-amount")
	public ResponseEntity<Double> getTotalAmount() {
	    return ResponseEntity.ok(service.getTotalAmount());
	}

	/**
	 * Анотация Указывает, что этот метод обрабатывает HTTP GET-запросы по пути
	 * /transactions. вызывает метод getAllTransactions() из сервиса
	 * TransactionService, который возвращает список всех транзакций.
	 * 
	 * @return Возвращает список транзакций в формате JSON.
	 */
	@GetMapping
	public ResponseEntity<List<Transaction>> getAllTransactions() {
		return ResponseEntity.ok(service.getAllTransactions());
	}
	
	 // 1. Использование при создании транзакции с строковой датой
    @PostMapping("/from-string")
    public ResponseEntity<?> createFromStringDate(
            @RequestBody @Valid TransactionDateRequest request,
            BindingResult bindingResult) {
        
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }

        try {
            // Преобразование строки в LocalDate
            LocalDate date = Transaction.parseCustomDate(request.getDateString());
            
            Transaction transaction = new Transaction();
            transaction.setDate(date);
            transaction.setCategory(request.getCategory());
            transaction.setAmount(request.getAmount());
            transaction.setType(request.getType());
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(service.addTransaction(transaction));
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest()
                    .body("Неверный формат даты. Используйте формат: ГГГГ.ДД.ММ");
        }
    }
    
 // 2. Возврат транзакций с форматированными датами
    @GetMapping("/formatted")
    public ResponseEntity<List<TransactionResponse>> getAllWithFormattedDates() {
        List<TransactionResponse> response = service.getAllTransactions().stream()
                .map(t -> new TransactionResponse(
                        t.getId(),
                        t.formatDate(), // Использование метода форматирования
                        t.getCategory(),
                        t.getAmount(),
                        t.getType().name()
                ))
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }

    // 3. Поиск по периоду с строковыми датами
    @GetMapping("/by-period-string")
    public ResponseEntity<?> getByStringPeriod(
            @RequestParam String start,
            @RequestParam String end) {
        
        try {
            LocalDate startDate = Transaction.parseCustomDate(start);
            LocalDate endDate = Transaction.parseCustomDate(end);
            
            if (startDate.isAfter(endDate)) {
                return ResponseEntity.badRequest()
                        .body("Дата начала периода должна быть раньше даты окончания");
            }
            
            return ResponseEntity.ok(service.getTransactionsByPeriod(startDate, endDate));
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest()
                    .body("Неверный формат даты. Используйте формат: ГГГГ.ДД.ММ");
        }
    }


	/**
	 * Анотация указывает, что этот метод обрабатывает HTTP POST-запросы по пути
	 * /transactions. Принимает объект Transaction из тела запроса.
	 * @param transaction Вызывает метод addTransaction() из сервиса
	 * TransactionService, который сохраняет транзакцию в базе данных.
	 * @return Возвращает сохраненную транзакцию в формате JSON.
	 */
	@PostMapping
	public ResponseEntity<?> addTransaction(@Valid @RequestBody Transaction transaction, BindingResult bindingResult) {
		if (bindingResult.hasErrors()) {
			return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
		}
		try {
			Transaction savedTransaction = service.addTransaction(transaction);
			return ResponseEntity.status(HttpStatus.CREATED).body(savedTransaction);
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}

	/**
	 * Вызывает метод getTotalIncome() из сервиса TransactionService, который
	 * возвращает суммарный доход (сумму всех транзакций с типом "income").
	 * 
	 * @return Возвращает число (суммарный доход) в формате JSON.
	 */
	@GetMapping("/total-income")
	public ResponseEntity<Double> getTotalIncome() {
        return ResponseEntity.ok(service.getTotalIncome());
    }

	/**
	 * Вызывает метод getTotalExpenses() из сервиса TransactionService, который
	 * возвращает суммарные расходы (сумму всех транзакций с типом "expense").
	 * Анотация Указывает, что этот метод обрабатывает HTTP GET-запросы по пути
	 * /transactions/total-expenses.
	 * 
	 * @return Возвращает число (суммарные расходы) в формате JSON.
	 */
	@GetMapping("/total-expenses")
	 public ResponseEntity<Double> getTotalExpenses() {
        return ResponseEntity.ok(service.getTotalExpenses());
    }


	@GetMapping("/by-type")
	public ResponseEntity<List<Transaction>> getTransactionsByType(
	        @RequestParam String type) {
	    try {
	        Transaction.TransactionType enumType = Transaction.TransactionType.valueOf(type.toUpperCase());
	        return ResponseEntity.ok(service.getTransactionsByType(enumType));
	    } catch (IllegalArgumentException e) {
	        return ResponseEntity.badRequest().body(null);
	    }
	}


	@GetMapping("/by-category")
	public ResponseEntity<List<Transaction>> getTransactionsByCategory(@RequestParam @NotBlank String category) {
        return ResponseEntity.ok(service.getTransactionsByCategory(category));
    }

	@GetMapping("/by-period")
	public ResponseEntity<List<Transaction>> getTransactionsByPeriod(
            @RequestParam @PastOrPresent LocalDate startDate,
            @RequestParam @PastOrPresent LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            return ResponseEntity.badRequest().body(null);
        }
        return ResponseEntity.ok(service.getTransactionsByPeriod(startDate, endDate));
    }
	@ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<String> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }

}
