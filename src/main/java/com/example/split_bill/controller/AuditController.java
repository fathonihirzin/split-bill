package com.example.split_bill.controller;

import com.example.split_bill.model.DTO.response.AuditResponse;
import com.example.split_bill.model.response.AllDataResponse;
import com.example.split_bill.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audits")
@RequiredArgsConstructor
public class AuditController {

    private final AuditService service;

    @GetMapping
    public ResponseEntity<AllDataResponse<AuditResponse>> get() {
        return service.audit();
    }
}
