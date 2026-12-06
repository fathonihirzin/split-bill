package com.example.split_bill.repository;

import com.example.split_bill.model.DTO.response.AuditResponse;
import com.example.split_bill.model.entity.Expense;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface AuditRepository extends Repository<Expense, Long> {
    @Query(value = """
        SELECT
            e.id,
            'EXPENSE' AS event_type,
            p.name,
            e.amount,
            e.created_at
        FROM split_bill_sc.expense e
        JOIN split_bill_sc.participant p ON p.id = e.paid_by
        
        UNION ALL
        
        SELECT
            py.id,
            'PAYMENT' AS event_type,
            p.name,
            py.amount,
            py.created_at
        FROM split_bill_sc.payment py
        JOIN split_bill_sc.participant p ON p.id = py.paid_by
        ORDER BY created_at DESC
        """, nativeQuery = true)
    List<AuditResponse> findAllAuditTrail();
}
