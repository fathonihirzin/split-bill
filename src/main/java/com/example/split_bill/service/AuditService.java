package com.example.split_bill.service;

import com.example.split_bill.model.DTO.response.AuditResponse;
import com.example.split_bill.model.response.AllDataResponse;
import org.springframework.http.ResponseEntity;

public interface AuditService {
    ResponseEntity<AllDataResponse<AuditResponse>> audit();
}
