package com.example.finance_app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class TransactionResponse {
	private Long id;
	private String formattedDate; // Дата в формате "yyyy.dd.MM"
	private String category;
	private double amount;
	private String type; // "INCOME" или "EXPENSE"

}
