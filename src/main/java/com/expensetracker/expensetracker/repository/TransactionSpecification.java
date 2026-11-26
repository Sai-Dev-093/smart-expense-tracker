package com.expensetracker.expensetracker.repository;

import com.expensetracker.expensetracker.entity.Transaction;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public final class TransactionSpecification {

    private TransactionSpecification() {
    }

    public static Specification<Transaction> hasTitle(String search) {
        String value = search.trim().toLowerCase(Locale.ROOT);
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("title")),
                        "%" + value + "%"
                );
    }

    public static Specification<Transaction> hasCategory(String category) {
        String value = category.trim().toLowerCase(Locale.ROOT);
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        criteriaBuilder.lower(root.get("category")),
                        value
                );
    }

    public static Specification<Transaction> belongsToUser(Long userId) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("user").get("id"), userId);
    }
}
