package com.example.split_bill.service.impl;

import com.example.split_bill.exception.custom.InvalidRequestException;
import com.example.split_bill.exception.custom.ResourceNotFoundException;
import com.example.split_bill.model.DTO.patch.PatchGroupRequest;
import com.example.split_bill.model.DTO.request.GroupRequest;
import com.example.split_bill.model.DTO.response.GroupResponse;
import com.example.split_bill.model.entity.Group;
import com.example.split_bill.model.entity.Participant;
import com.example.split_bill.model.response.*;
import com.example.split_bill.repository.GroupRepository;
import com.example.split_bill.repository.ParticipantRepository;
import com.example.split_bill.service.GroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GroupServiceImpl implements GroupService {

    private final GroupRepository groupRepository;
    private final ParticipantRepository participantRepository;

    @Override
    @Transactional
    public ResponseEntity<DataResponse<GroupResponse>> create(GroupRequest req) {
        if (groupRepository.existsByName(req.getName()))
            throw new InvalidRequestException("Group name already exists");

        List<Participant> participants = req.getParticipantIds().stream()
                .distinct()
                .map(id -> participantRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Participant not found: " + id)))
                .toList();

        Group g = new Group();
        g.setName(req.getName());
        g.setParticipants(new ArrayList<>(participants));
        return Responses.created(GroupResponse.from(groupRepository.save(g)));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<AllDataResponse<GroupResponse>> list() {
        List<GroupResponse> data = groupRepository.findAllWithParticipants().stream()
                .map(GroupResponse::from).toList();
        return Responses.fetchedList(data);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<DataResponse<GroupResponse>> findById(Long id) {
        Group g = groupRepository.findByIdWithParticipants(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResponseMessage.DATA_NOT_FOUND));
        return Responses.fetched(GroupResponse.from(g));
    }

    @Override
    @Transactional
    public ResponseEntity<DataResponse<GroupResponse>> update(Long id, GroupRequest req) {
        Group g = groupRepository.findByIdWithParticipants(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResponseMessage.DATA_NOT_FOUND));

        List<Participant> participants = req.getParticipantIds().stream()
                .distinct()
                .map(pid -> participantRepository.findById(pid)
                        .orElseThrow(() -> new ResourceNotFoundException("Participant not found: " + pid)))
                .toList();

        g.setName(req.getName());
        g.getParticipants().clear();
        g.getParticipants().addAll(participants);
        return Responses.updated(GroupResponse.from(groupRepository.save(g)));
    }

    @Override
    @Transactional
    public ResponseEntity<DataResponse<GroupResponse>> patch(Long id, PatchGroupRequest req) {
        Group g = groupRepository.findByIdWithParticipants(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResponseMessage.DATA_NOT_FOUND));

        if (req.getName() != null) {
            if (!req.getName().equals(g.getName()) && groupRepository.existsByName(req.getName()))
                throw new InvalidRequestException("Group name already exists");
            g.setName(req.getName());
        }

        if (req.getParticipantIds() != null) {
            if (req.getParticipantIds().isEmpty())
                throw new InvalidRequestException("participantIds cannot be empty; omit the field to leave participants unchanged");

            List<Participant> participants = req.getParticipantIds().stream()
                    .distinct()
                    .map(pid -> participantRepository.findById(pid)
                            .orElseThrow(() -> new ResourceNotFoundException("Participant not found: " + pid)))
                    .toList();
            g.getParticipants().clear();
            g.getParticipants().addAll(participants);
        }

        return Responses.updated(GroupResponse.from(groupRepository.save(g)));
    }

    @Override
    @Transactional
    public ResponseEntity<DefaultResponse> delete(Long id) {
        Group g = groupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResponseMessage.DATA_NOT_FOUND));
        try {
            groupRepository.delete(g);
        } catch (DataIntegrityViolationException ex) {
            throw new InvalidRequestException("Group cannot be deleted: it still has expenses");
        }
        return Responses.deleted();
    }
}
