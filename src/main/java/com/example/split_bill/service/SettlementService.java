package com.example.split_bill.service;

import com.example.split_bill.model.DTO.response.ExpenseSettlement;
import com.example.split_bill.model.response.AllDataResponse;
import org.springframework.http.ResponseEntity;

public interface SettlementService {
    ResponseEntity<AllDataResponse<ExpenseSettlement>> calculate(Long groupId);
}
