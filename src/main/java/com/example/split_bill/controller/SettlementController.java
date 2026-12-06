package com.example.split_bill.controller;

import com.example.split_bill.model.DTO.response.ExpenseSettlement;
import com.example.split_bill.model.response.AllDataResponse;
import com.example.split_bill.service.SettlementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/settlements")
@RequiredArgsConstructor
public class SettlementController {

    private final SettlementService service;

    @GetMapping
    public ResponseEntity<AllDataResponse<ExpenseSettlement>> get(@RequestParam Long groupId) {
        return service.calculate(groupId);
    }
}
