package com.example.finance_app.dto;

import com.example.finance_app.model.Transaction.TransactionType;

import jakarta.persistence.Column;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class TransactionDateRequest {
	  @NotBlank(message = "Дата обязательна")
	    private String dateString; // Формат "yyyy.dd.MM"
	    
	    @NotBlank(message = "Категория обязательна")
	    private String category;
	    
	    @Positive(message = "Сумма должна быть положительной")
	    private double amount;
	    
	    @NotNull(message = "Тип транзакции обязателен")
	    private TransactionType type;
	    
	    @Transient	// Поле не будет сохраняться в бд
	    @Column
	    private double total;

	    // Геттеры и сеттеры
	    public String getDateString() {
	        return dateString;
	    }

	    public void setDateString(String dateString) {
	        this.dateString = dateString;
	    }

	    public String getCategory() {
	        return category;
	    }

	    public void setCategory(String category) {
	        this.category = category;
	    }

	    public double getAmount() {
	        return amount;
	    }

	    public void setAmount(double amount) {
	        this.amount = amount;
	    }

	    public TransactionType getType() {
	        return type;
	    }

	    public void setType(TransactionType type) {
	        this.type = type;
	    }

}
