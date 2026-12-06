package com.example.split_bill.model.DTO.response;

import com.example.split_bill.helper.ExpenseSettlementCalculator;
import com.example.split_bill.helper.ExpenseStatus;
import com.example.split_bill.model.entity.Expense;

import java.math.BigDecimal;

public record ExpenseResponse(
        Long id,
        String name,
        String category,
        Long groupId,
        String groupName,
        Long paidByParticipantId,
        String paidByParticipantName,
        BigDecimal amount,
        int serviceChargePct,
        BigDecimal serviceCharge,
        BigDecimal totalAmount,
        ExpenseStatus status
) {
    public static ExpenseResponse from(Expense e) {
        return new ExpenseResponse(
                e.getId(), e.getName(), e.getCategory(),
                e.getGroup().getId(), e.getGroup().getName(),
                e.getPaidBy().getId(), e.getPaidBy().getName(),
                e.getAmount(), e.getServiceChargePct() ,e.getServiceCharge(), e.getTotalAmount(),
                ExpenseSettlementCalculator.status(e)
        );
    }
}
