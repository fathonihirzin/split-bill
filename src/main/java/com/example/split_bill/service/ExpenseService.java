package com.example.split_bill.service;

import com.example.split_bill.model.DTO.patch.PatchExpenseRequest;
import com.example.split_bill.model.DTO.request.CreateExpenseRequest;
import com.example.split_bill.model.DTO.request.UpdateExpenseRequest;
import com.example.split_bill.model.DTO.response.ExpenseResponse;
import com.example.split_bill.model.response.AllDataResponse;
import com.example.split_bill.model.response.DataResponse;
import com.example.split_bill.model.response.DefaultResponse;
import org.springframework.http.ResponseEntity;

public interface ExpenseService {
    ResponseEntity<DataResponse<ExpenseResponse>> create(Long groupId, CreateExpenseRequest req);
    ResponseEntity<AllDataResponse<ExpenseResponse>> list(Long groupId, String category);
    ResponseEntity<DataResponse<ExpenseResponse>> findById(Long id);
    ResponseEntity<DataResponse<ExpenseResponse>> update(Long id, UpdateExpenseRequest req);
    ResponseEntity<DataResponse<ExpenseResponse>> patch(Long id, PatchExpenseRequest req);
    ResponseEntity<DefaultResponse> delete(Long id);
}
