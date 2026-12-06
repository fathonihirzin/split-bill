package com.example.split_bill.service;

import com.example.split_bill.model.DTO.request.PaymentRequest;
import com.example.split_bill.model.DTO.response.PaymentResponse;
import com.example.split_bill.model.response.AllDataResponse;
import com.example.split_bill.model.response.DataResponse;
import com.example.split_bill.model.response.DefaultResponse;
import org.springframework.http.ResponseEntity;

public interface PaymentService {
    ResponseEntity<DataResponse<PaymentResponse>> create(PaymentRequest req);
    ResponseEntity<AllDataResponse<PaymentResponse>> listByExpense(Long expenseId);
    ResponseEntity<DefaultResponse> delete(Long id);
}
