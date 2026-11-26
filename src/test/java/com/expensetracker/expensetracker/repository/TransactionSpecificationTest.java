
package com.expensetracker.expensetracker.repository;

import com.expensetracker.expensetracker.entity.Transaction;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

class TransactionSpecificationTest {

    @Test
    void testHasTitle() {

        Root<Transaction> root = mock(Root.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path<String> titlePath = mock(Path.class);
        Predicate expectedPredicate = mock(Predicate.class);

        when(root.<String>get("title")).thenReturn(titlePath);
        when(cb.lower(titlePath)).thenReturn(titlePath);
        when(cb.like(titlePath, "%coffee%"))
                .thenReturn(expectedPredicate);

        Specification<Transaction> specification =
                TransactionSpecification.hasTitle("Coffee");

        Predicate result =
                specification.toPredicate(root, null, cb);

        assertSame(expectedPredicate, result);

        verify(root).get("title");
        verify(cb).lower(titlePath);
        verify(cb).like(titlePath, "%coffee%");
    }

    @Test
    void testHasCategory() {

        Root<Transaction> root = mock(Root.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path<String> categoryPath = mock(Path.class);
        Predicate expectedPredicate = mock(Predicate.class);

        when(root.<String>get("category")).thenReturn(categoryPath);
        when(cb.lower(categoryPath)).thenReturn(categoryPath);
        when(cb.equal(categoryPath, "food"))
                .thenReturn(expectedPredicate);

        Specification<Transaction> specification =
                TransactionSpecification.hasCategory("Food");

        Predicate result =
                specification.toPredicate(root, null, cb);

        assertSame(expectedPredicate, result);

        verify(root).get("category");
        verify(cb).lower(categoryPath);
        verify(cb).equal(categoryPath, "food");
    }

    @Test
    void testBelongsToUser() {

        Root<Transaction> root = mock(Root.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path<Object> userPath = mock(Path.class);
        Path<Long> userIdPath = mock(Path.class);

        Predicate expectedPredicate = mock(Predicate.class);

        Long userId = 101L;

        when(root.<Object>get("user")).thenReturn(userPath);
        when(userPath.<Long>get("id")).thenReturn(userIdPath);

        when(cb.equal(userIdPath, userId))
                .thenReturn(expectedPredicate);

        Specification<Transaction> specification =
                TransactionSpecification.belongsToUser(userId);

        Predicate result =
                specification.toPredicate(root, null, cb);

        assertSame(expectedPredicate, result);

        verify(root).get("user");
        verify(userPath).get("id");
        verify(cb).equal(userIdPath, userId);
    }
}
