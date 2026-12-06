package com.example.split_bill.repository;

import com.example.split_bill.model.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @Query("""
        SELECT p FROM Payment p
        JOIN FETCH p.paidBy
        WHERE p.expense.id = :expenseId
        """)
    List<Payment> findByExpenseIdWithParticipant(@Param("expenseId") Long expenseId);
}
