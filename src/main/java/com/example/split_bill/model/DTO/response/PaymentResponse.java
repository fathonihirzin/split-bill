package com.example.split_bill.model.DTO.response;

import com.example.split_bill.model.entity.Payment;

import java.math.BigDecimal;

public record PaymentResponse(
        Long id,
        Long paidByParticipantId,
        String paidByParticipantName,
        BigDecimal amount
) {
    public static PaymentResponse from(Payment p) {
        return new PaymentResponse(
                p.getId(),
                p.getPaidBy().getId(),
                p.getPaidBy().getName(),
                p.getAmount()
        );
    }
}
