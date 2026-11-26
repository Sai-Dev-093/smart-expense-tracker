package com.expensetracker.expensetracker.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.expensetracker.expensetracker.dto.TransactionRequestDTO;
import com.expensetracker.expensetracker.dto.TransactionResponseDTO;
import com.expensetracker.expensetracker.entity.Transaction;
import com.expensetracker.expensetracker.service.TransactionService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;



@RestController
@RequestMapping("/api/transactions")
@SecurityRequirement(name = "bearerAuth")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }



    @PostMapping
    public ResponseEntity<TransactionResponseDTO> createTransaction(
            @Valid @RequestBody TransactionRequestDTO dto,
            Authentication authentication) {

        // 1. Get logged-in user's email
        String email = authentication.getName();

        // 2. Create transaction
        Transaction savedTransaction =
                transactionService.createTransaction(dto, email);

        // 3. Convert Entity into Response DTO
        TransactionResponseDTO response =
                new TransactionResponseDTO(
                        savedTransaction.getId(),
                        savedTransaction.getTitle(),
                        savedTransaction.getAmount(),
                        savedTransaction.getCategory(),
                        savedTransaction.getType(),
                        savedTransaction.getDate(),
                        savedTransaction.getUser().getId()
                );

        // 4. Return response
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }




    @GetMapping
    public ResponseEntity<List<TransactionResponseDTO>> getAllTransactions(
            Authentication authentication) {

        // 1. Get logged-in user's email
        String email = authentication.getName();

        // 2. Fetch only this user's transactions
        List<Transaction> transactions =
                transactionService.getAllTransactions(email);

        // 3. Convert Transaction entities into DTOs
        List<TransactionResponseDTO> response =
                transactions.stream()
                        .map(transaction ->
                                new TransactionResponseDTO(
                                        transaction.getId(),
                                        transaction.getTitle(),
                                        transaction.getAmount(),
                                        transaction.getCategory(),
                                        transaction.getType(),
                                        transaction.getDate(),
                                        transaction.getUser().getId()
                                )
                        )
                        .toList();

        // 4. Return clean response
        return ResponseEntity.ok(response);
    }



    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponseDTO> getTransactionById(
            @PathVariable Long id,
            Authentication authentication) {

        // 1. Get logged-in user's email
        String email = authentication.getName();

        // 2. Find transaction belonging to this user
        Transaction transaction =
                transactionService.getTransactionById(id, email);

        // 3. Convert Entity into Response DTO
        TransactionResponseDTO response =
                new TransactionResponseDTO(
                        transaction.getId(),
                        transaction.getTitle(),
                        transaction.getAmount(),
                        transaction.getCategory(),
                        transaction.getType(),
                        transaction.getDate(),
                        transaction.getUser().getId()
                );

        // 4. Return DTO
        return ResponseEntity.ok(response);
    }



    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(
            @PathVariable Long id,
            Authentication authentication) {

        // Get logged-in user's email
        String email = authentication.getName();

        // Delete only if transaction belongs to this user
        transactionService.deleteTransaction(id, email);

        return ResponseEntity.noContent().build();
    }



    @PutMapping("/{id}")
    public ResponseEntity<TransactionResponseDTO> updateTransaction(
            @PathVariable Long id,
            @Valid @RequestBody TransactionRequestDTO dto,
            Authentication authentication) {

        // 1. Get logged-in user's email
        String email = authentication.getName();

        // 2. Update only the user's own transaction
        Transaction updatedTransaction =
                transactionService.updateTransaction(id, dto, email);

        // 3. Convert Entity into Response DTO
        TransactionResponseDTO response =
                new TransactionResponseDTO(
                        updatedTransaction.getId(),
                        updatedTransaction.getTitle(),
                        updatedTransaction.getAmount(),
                        updatedTransaction.getCategory(),
                        updatedTransaction.getType(),
                        updatedTransaction.getDate(),
                        updatedTransaction.getUser().getId()
                );

        // 4. Return clean response
        return ResponseEntity.ok(response);
    }



    @GetMapping("/search")
    public ResponseEntity<List<TransactionResponseDTO>> searchTransactions(
            @RequestParam String title,
            Authentication authentication) {

        // 1. Get logged-in user's email
        String email = authentication.getName();

        // 2. Search only this user's transactions
        List<Transaction> transactions =
                transactionService.searchTransactions(title, email);

        // 3. Convert Entity objects into DTO objects
        List<TransactionResponseDTO> response =
                transactions.stream()
                        .map(transaction ->
                                new TransactionResponseDTO(
                                        transaction.getId(),
                                        transaction.getTitle(),
                                        transaction.getAmount(),
                                        transaction.getCategory(),
                                        transaction.getType(),
                                        transaction.getDate(),
                                        transaction.getUser().getId()
                                )
                        )
                        .toList();

        // 4. Return clean response
        return ResponseEntity.ok(response);
    }



    @GetMapping("/filter/category")
    public ResponseEntity<List<TransactionResponseDTO>> filterByCategory(
            @RequestParam String category,
            Authentication authentication) {

        // 1. Get logged-in user's email
        String email = authentication.getName();

        // 2. Fetch only this user's matching transactions
        List<Transaction> transactions =
                transactionService.filterByCategory(category, email);

        // 3. Convert entities into response DTOs
        List<TransactionResponseDTO> response =
                transactions.stream()
                        .map(transaction ->
                                new TransactionResponseDTO(
                                        transaction.getId(),
                                        transaction.getTitle(),
                                        transaction.getAmount(),
                                        transaction.getCategory(),
                                        transaction.getType(),
                                        transaction.getDate(),
                                        transaction.getUser().getId()
                                )
                        )
                        .toList();

        // 4. Return clean response
        return ResponseEntity.ok(response);
    }




    @GetMapping("/filter/type")
    public ResponseEntity<List<TransactionResponseDTO>> filterByType(
            @RequestParam String type,
            Authentication authentication) {

        // 1. Get logged-in user's email
        String email = authentication.getName();

        // 2. Fetch only this user's transactions
        List<Transaction> transactions =
                transactionService.filterByType(type, email);

        // 3. Convert entities into response DTOs
        List<TransactionResponseDTO> response =
                transactions.stream()
                        .map(transaction ->
                                new TransactionResponseDTO(
                                        transaction.getId(),
                                        transaction.getTitle(),
                                        transaction.getAmount(),
                                        transaction.getCategory(),
                                        transaction.getType(),
                                        transaction.getDate(),
                                        transaction.getUser().getId()
                                )
                        )
                        .toList();

        // 4. Return clean response
        return ResponseEntity.ok(response);
    }

    @GetMapping("/sort")
    public ResponseEntity<List<TransactionResponseDTO>> getSortedTransactions(
            @RequestParam(defaultValue = "type") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            Authentication authentication) {

        // 1. Get logged-in user's email
        String email = authentication.getName();

        // 2. Fetch only this user's sorted transactions
        List<Transaction> transactions =
                transactionService.getSortedTransactions(
                        email, sortBy, direction
                );

        // 3. Convert entities into response DTOs
        List<TransactionResponseDTO> response =
                transactions.stream()
                        .map(transaction ->
                                new TransactionResponseDTO(
                                        transaction.getId(),
                                        transaction.getTitle(),
                                        transaction.getAmount(),
                                        transaction.getCategory(),
                                        transaction.getType(),
                                        transaction.getDate(),
                                        transaction.getUser().getId()
                                )
                        )
                        .toList();

        // 4. Return clean response
        return ResponseEntity.ok(response);
    }

    @GetMapping("/page")
    public ResponseEntity<Page<TransactionResponseDTO>> getTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        // 1. Get logged-in user's email
        String email = authentication.getName();

        // 2. Fetch this user's paginated transactions
        Page<Transaction> transactions =
                transactionService.getTransactions(email, page, size);

        // 3. Convert each Transaction into a Response DTO
        Page<TransactionResponseDTO> response =
                transactions.map(transaction ->
                        new TransactionResponseDTO(
                                transaction.getId(),
                                transaction.getTitle(),
                                transaction.getAmount(),
                                transaction.getCategory(),
                                transaction.getType(),
                                transaction.getDate(),
                                transaction.getUser().getId()
                        )
                );

        // 4. Return the paginated DTO response
        return ResponseEntity.ok(response);
    }


    @GetMapping("/advanced")
    public ResponseEntity<Page<TransactionResponseDTO>> getAdvancedTransactions(

            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "amount") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        // 1. Get logged-in user's email
        String email = authentication.getName();

        // 2. Fetch filtered and paginated transactions
        Page<Transaction> transactions =
                transactionService.getAdvancedTransactions(
                        email,
                        search,
                        category,
                        sortBy,
                        direction,
                        page,
                        size
                );

        // 3. Convert Transaction entities into DTOs
        Page<TransactionResponseDTO> response =
                transactions.map(transaction ->
                        new TransactionResponseDTO(
                                transaction.getId(),
                                transaction.getTitle(),
                                transaction.getAmount(),
                                transaction.getCategory(),
                                transaction.getType(),
                                transaction.getDate(),
                                transaction.getUser().getId()
                        )
                );

        // 4. Return clean paginated response
        return ResponseEntity.ok(response);
    }

}