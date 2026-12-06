package com.example.split_bill.controller;

import com.example.split_bill.model.DTO.request.PaymentRequest;
import com.example.split_bill.model.DTO.response.PaymentResponse;
import com.example.split_bill.model.response.AllDataResponse;
import com.example.split_bill.model.response.DataResponse;
import com.example.split_bill.model.response.DefaultResponse;
import com.example.split_bill.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService service;

    @PostMapping
    public ResponseEntity<DataResponse<PaymentResponse>> create(@Valid @RequestBody PaymentRequest r) {
        return service.create(r);
    }

    @GetMapping
    public ResponseEntity<AllDataResponse<PaymentResponse>> list(@RequestParam Long expenseId) {
        return service.listByExpense(expenseId);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<DefaultResponse> delete(@PathVariable Long id) {
        return service.delete(id);
    }
}
