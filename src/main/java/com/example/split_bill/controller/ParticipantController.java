package com.example.split_bill.controller;

import com.example.split_bill.model.DTO.patch.PatchParticipantRequest;
import com.example.split_bill.model.DTO.request.ParticipantRequest;
import com.example.split_bill.model.DTO.response.ParticipantResponse;
import com.example.split_bill.model.response.AllDataResponse;
import com.example.split_bill.model.response.DataResponse;
import com.example.split_bill.model.response.DefaultResponse;
import com.example.split_bill.service.ParticipantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/participants")
@RequiredArgsConstructor
public class ParticipantController {

    private final ParticipantService service;

    @PostMapping
    public ResponseEntity<DataResponse<ParticipantResponse>> create(@Valid @RequestBody ParticipantRequest r) {
        return service.create(r);
    }

    @GetMapping
    public ResponseEntity<AllDataResponse<ParticipantResponse>> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DataResponse<ParticipantResponse>> get(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DataResponse<ParticipantResponse>> update(@PathVariable Long id,
                                                                    @Valid @RequestBody ParticipantRequest r) {
        return service.update(id, r);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DataResponse<ParticipantResponse>> patch(@PathVariable Long id,
                                                                   @Valid @RequestBody PatchParticipantRequest r) {
        return service.patch(id, r);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<DefaultResponse> delete(@PathVariable Long id) {
        return service.delete(id);
    }
}
