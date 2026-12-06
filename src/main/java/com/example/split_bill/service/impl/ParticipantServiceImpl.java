package com.example.split_bill.service.impl;

import com.example.split_bill.exception.custom.InvalidRequestException;
import com.example.split_bill.exception.custom.ResourceNotFoundException;
import com.example.split_bill.model.DTO.patch.PatchParticipantRequest;
import com.example.split_bill.model.DTO.request.ParticipantRequest;
import com.example.split_bill.model.DTO.response.ParticipantResponse;
import com.example.split_bill.model.entity.Participant;
import com.example.split_bill.model.response.*;
import com.example.split_bill.repository.ParticipantRepository;
import com.example.split_bill.service.ParticipantService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ParticipantServiceImpl implements ParticipantService {

    private final ParticipantRepository participantRepository;

    @Override
    @Transactional
    public ResponseEntity<DataResponse<ParticipantResponse>> create(ParticipantRequest req) {
        Participant p = new Participant();
        p.setName(req.getName());
        return Responses.created(ParticipantResponse.from(participantRepository.save(p)));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<AllDataResponse<ParticipantResponse>> list() {
        List<ParticipantResponse> data = participantRepository.findAll().stream()
                .map(ParticipantResponse::from).toList();
        return Responses.fetchedList(data);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<DataResponse<ParticipantResponse>> findById(Long id) {
        Participant p = participantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResponseMessage.DATA_NOT_FOUND));
        return Responses.fetched(ParticipantResponse.from(p));
    }

    @Override
    @Transactional
    public ResponseEntity<DataResponse<ParticipantResponse>> update(Long id, ParticipantRequest req) {
        Participant p = participantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResponseMessage.DATA_NOT_FOUND));
        p.setName(req.getName());
        return Responses.updated(ParticipantResponse.from(participantRepository.save(p)));
    }

    @Override
    @Transactional
    public ResponseEntity<DataResponse<ParticipantResponse>> patch(Long id, PatchParticipantRequest req) {
        Participant p = participantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResponseMessage.DATA_NOT_FOUND));

        if (req.getName() != null) p.setName(req.getName());

        return Responses.updated(ParticipantResponse.from(participantRepository.save(p)));
    }

    @Override
    @Transactional
    public ResponseEntity<DefaultResponse> delete(Long id) {
        Participant p = participantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResponseMessage.DATA_NOT_FOUND));
        try {
            participantRepository.delete(p);
        } catch (DataIntegrityViolationException ex) {
            throw new InvalidRequestException("Participant cannot be deleted: still referenced");
        }
        return Responses.deleted();
    }
}
