package com.example.split_bill.repository;

import com.example.split_bill.model.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    @Query("""
        SELECT DISTINCT e FROM Expense e
        JOIN FETCH e.group
        JOIN FETCH e.paidBy
        LEFT JOIN FETCH e.payments p
        LEFT JOIN FETCH p.paidBy
        WHERE e.id = :id
        """)
    Optional<Expense> findByIdWithDetails(@Param("id") Long id);

    @Query("""
        SELECT DISTINCT e FROM Expense e
        JOIN FETCH e.group
        JOIN FETCH e.paidBy
        LEFT JOIN FETCH e.payments p
        LEFT JOIN FETCH p.paidBy
        WHERE e.group.id = :groupId
        """)
    List<Expense> findByGroupIdWithDetails(@Param("groupId") Long groupId);

    @Query("""
        SELECT DISTINCT e FROM Expense e
        JOIN FETCH e.group
        JOIN FETCH e.paidBy
        LEFT JOIN FETCH e.payments p
        LEFT JOIN FETCH p.paidBy
        WHERE e.group.id = :groupId
                AND (
                     CAST(:category AS String) IS NULL
                     OR LOWER(e.category) = LOWER(CAST(:category AS String))
                     )
        """)
    List<Expense> findByGroupIdAndCategoryWithDetails(@Param("groupId") Long groupId, @Param("category") String category);

    @Query("""
        SELECT DISTINCT e FROM Expense e
        JOIN FETCH e.group
        JOIN FETCH e.paidBy
        LEFT JOIN FETCH e.payments p
        LEFT JOIN FETCH p.paidBy
        """)
    List<Expense> findAllWithDetails();
}
