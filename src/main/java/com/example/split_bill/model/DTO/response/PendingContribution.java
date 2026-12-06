package com.example.split_bill.model.DTO.response;

import java.math.BigDecimal;

public record PendingContribution(
        Long participantId,
        String participantName,
        BigDecimal suggestedAmount
) {}
