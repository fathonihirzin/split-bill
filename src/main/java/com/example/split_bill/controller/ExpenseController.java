package com.example.split_bill.controller;

import com.example.split_bill.model.DTO.patch.PatchExpenseRequest;
import com.example.split_bill.model.DTO.request.CreateExpenseRequest;
import com.example.split_bill.model.DTO.request.UpdateExpenseRequest;
import com.example.split_bill.model.DTO.response.ExpenseResponse;
import com.example.split_bill.model.response.AllDataResponse;
import com.example.split_bill.model.response.DataResponse;
import com.example.split_bill.model.response.DefaultResponse;
import com.example.split_bill.service.ExpenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService service;

    @PostMapping
    public ResponseEntity<DataResponse<ExpenseResponse>> create(@RequestParam Long groupId,
                                                                @Valid @RequestBody CreateExpenseRequest r) {
        return service.create(groupId, r);
    }

    @GetMapping
    public ResponseEntity<AllDataResponse<ExpenseResponse>> list(@RequestParam(required = false) Long groupId,
                                                                 @RequestParam(required = false) String category) {
        return service.list(groupId, category);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DataResponse<ExpenseResponse>> get(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DataResponse<ExpenseResponse>> update(@PathVariable Long id,
                                                                @Valid @RequestBody UpdateExpenseRequest r) {
        return service.update(id, r);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DataResponse<ExpenseResponse>> patch(@PathVariable Long id,
                                                               @Valid @RequestBody PatchExpenseRequest r) {
        return service.patch(id, r);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<DefaultResponse> delete(@PathVariable Long id) {
        return service.delete(id);
    }
}
