package com.example.split_bill.service;

import com.example.split_bill.model.DTO.patch.PatchParticipantRequest;
import com.example.split_bill.model.DTO.request.ParticipantRequest;
import com.example.split_bill.model.DTO.response.ParticipantResponse;
import com.example.split_bill.model.response.AllDataResponse;
import com.example.split_bill.model.response.DataResponse;
import com.example.split_bill.model.response.DefaultResponse;
import org.springframework.http.ResponseEntity;

public interface ParticipantService {
    ResponseEntity<DataResponse<ParticipantResponse>> create(ParticipantRequest req);
    ResponseEntity<AllDataResponse<ParticipantResponse>> list();
    ResponseEntity<DataResponse<ParticipantResponse>> findById(Long id);
    ResponseEntity<DataResponse<ParticipantResponse>> update(Long id, ParticipantRequest req);
    ResponseEntity<DataResponse<ParticipantResponse>> patch(Long id, PatchParticipantRequest req);
    ResponseEntity<DefaultResponse> delete(Long id);
}
