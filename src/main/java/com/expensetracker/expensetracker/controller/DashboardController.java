package com.expensetracker.expensetracker.controller;

import com.expensetracker.expensetracker.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import java.math.BigDecimal;
import java.util.List;


@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final TransactionService transactionService;

    public DashboardController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/income")
    public ResponseEntity<BigDecimal> getTotalIncome(
            Authentication authentication) {

        String email = authentication.getName();

        BigDecimal income =
                transactionService.getTotalByType(email, "INCOME");

        return ResponseEntity.ok(income);
    }

    @GetMapping("/expenses")
    public ResponseEntity<BigDecimal> getTotalExpenses(
            Authentication authentication) {

        String email = authentication.getName();

        BigDecimal expenses =
                transactionService.getTotalByType(email, "EXPENSE");

        return ResponseEntity.ok(expenses);
    }
    @GetMapping("/balance")
    public ResponseEntity<BigDecimal> getBalance(
            Authentication authentication) {

        String email = authentication.getName();

        BigDecimal balance = transactionService.getBalance(email);

        return ResponseEntity.ok(balance);
    }
    @GetMapping("/count")
    public ResponseEntity<Long> getTransactionCount(
            Authentication authentication) {

        String email = authentication.getName();

        long count = transactionService.getTransactionCount(email);

        return ResponseEntity.ok(count);
    }
    @GetMapping("/expenses-by-category")
    public ResponseEntity<List<Object[]>> getExpensesByCategory(
            Authentication authentication) {

        // Get logged-in user's email
        String email = authentication.getName();

        // Get only this user's category-wise expenses
        List<Object[]> expenses =
                transactionService.getExpensesByCategory(email);

        return ResponseEntity.ok(expenses);
    }
}