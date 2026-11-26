
package com.expensetracker.expensetracker.controller;

import com.expensetracker.expensetracker.dto.BudgetRequestDTO;
import com.expensetracker.expensetracker.dto.BudgetResponseDTO;
import com.expensetracker.expensetracker.entity.Budget;
import com.expensetracker.expensetracker.service.BudgetService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }


    @PostMapping
    public ResponseEntity<BudgetResponseDTO> createOrUpdateBudget(
            @Valid @RequestBody BudgetRequestDTO dto,
            Authentication authentication) {

        // 1. Get logged-in user's email
        String email = authentication.getName();

        // 2. Create or update this user's budget
        Budget savedBudget = budgetService.createOrUpdateBudget(
                email,
                dto.getAmount(),
                dto.getMonth(),
                dto.getYear()
        );

        // 3. Prepare response DTO
        BudgetResponseDTO response = new BudgetResponseDTO(
                savedBudget.getId(),
                savedBudget.getAmount(),
                savedBudget.getMonth(),
                savedBudget.getYear(),
                savedBudget.getUser().getId()
        );

        return ResponseEntity.ok(response);
    }



    @GetMapping("/{year}/{month}")
    public ResponseEntity<BudgetResponseDTO> getBudget(
            @PathVariable Integer year,
            @PathVariable Integer month,
            Authentication authentication) {

        // Get logged-in user's email
        String email = authentication.getName();

        // Retrieve only this user's budget
        Budget budget = budgetService.getBudget(
                email, month, year
        );

        // Prepare response
        BudgetResponseDTO response = new BudgetResponseDTO(
                budget.getId(),
                budget.getAmount(),
                budget.getMonth(),
                budget.getYear(),
                budget.getUser().getId()
        );

        return ResponseEntity.ok(response);
    }


    @DeleteMapping("/{year}/{month}")
    public ResponseEntity<Void> deleteBudget(
            @PathVariable Integer year,
            @PathVariable Integer month,
            Authentication authentication) {

        // Get logged-in user's email
        String email = authentication.getName();

        // Delete only this user's budget
        budgetService.deleteBudget(email, month, year);

        return ResponseEntity.noContent().build();
    }


}
