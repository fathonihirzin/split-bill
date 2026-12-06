package com.example.split_bill.model.DTO.response;

import com.example.split_bill.helper.ExpenseStatus;

import java.math.BigDecimal;
import java.util.List;

public record ExpenseSettlement(
        Long expenseId,
        String expenseName,
        Long paidByParticipantId,
        String paidByParticipantName,
        BigDecimal amount,
        int serviceChargePct,
        BigDecimal serviceChargeAmount,
        BigDecimal totalAmount,
        BigDecimal paidAmount,
        BigDecimal remainingAmount,
        ExpenseStatus status,
        List<PaymentResponse> contributors,
        List<PendingContribution> pendingContributions
) {}
