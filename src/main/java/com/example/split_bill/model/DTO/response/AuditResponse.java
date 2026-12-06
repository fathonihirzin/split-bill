package com.example.split_bill.model.DTO.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface AuditResponse {
    Long getId();
    String getEventType();
    String getName();
    BigDecimal getAmount();
    LocalDateTime getCreatedAt();
}
