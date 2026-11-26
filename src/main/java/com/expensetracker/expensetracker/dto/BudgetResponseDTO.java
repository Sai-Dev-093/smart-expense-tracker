
package com.expensetracker.expensetracker.dto;

import java.math.BigDecimal;

public class BudgetResponseDTO {

    private Long id;
    private BigDecimal amount;
    private Integer month;
    private Integer year;
    private Long userId;

    public BudgetResponseDTO() {
    }

    public BudgetResponseDTO(
            Long id,
            BigDecimal amount,
            Integer month,
            Integer year,
            Long userId) {

        this.id = id;
        this.amount = amount;
        this.month = month;
        this.year = year;
        this.userId = userId;
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Integer getMonth() {
        return month;
    }

    public Integer getYear() {
        return year;
    }

    public Long getUserId() {
        return userId;
    }
}
