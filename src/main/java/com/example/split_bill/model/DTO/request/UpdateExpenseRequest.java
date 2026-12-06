package com.example.split_bill.model.DTO.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateExpenseRequest {
    @NotBlank
    private String name;

    @NotNull
    private Long paidBy;

    @NotNull @Positive
    private BigDecimal amount;
}
