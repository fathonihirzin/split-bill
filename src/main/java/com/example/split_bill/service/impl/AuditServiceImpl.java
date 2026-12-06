package com.example.split_bill.service.impl;

import com.example.split_bill.model.DTO.response.AuditResponse;
import com.example.split_bill.model.response.AllDataResponse;
import com.example.split_bill.model.response.Responses;
import com.example.split_bill.repository.AuditRepository;
import com.example.split_bill.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {

    private final AuditRepository auditRepository;

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<AllDataResponse<AuditResponse>> audit() {
        List<AuditResponse> data = auditRepository.findAllAuditTrail();
        return Responses.fetchedList(data);
    }
}
