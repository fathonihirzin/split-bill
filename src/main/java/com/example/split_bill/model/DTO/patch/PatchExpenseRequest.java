package com.example.split_bill.model.DTO.patch;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatchExpenseRequest {
    @Size(min = 1, max = 255)
    private String name;

    private Long paidBy;

    @Positive
    private BigDecimal amount;
}
