
package com.expensetracker.expensetracker.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionResponseDTO {

    private Long id;
    private String title;
    private BigDecimal amount;
    private String category;
    private String type;
    private LocalDate date;
    private Long userId;

    public TransactionResponseDTO(
            Long id,
            String title,
            BigDecimal amount,
            String category,
            String type,
            LocalDate date,
            Long userId) {

        this.id = id;
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.type = type;
        this.date = date;
        this.userId = userId;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public String getType() {
        return type;
    }

    public LocalDate getDate() {
        return date;
    }

    public Long getUserId() {
        return userId;
    }
}
