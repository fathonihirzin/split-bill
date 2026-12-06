package com.example.split_bill.model.DTO.response;

import com.example.split_bill.model.entity.Participant;

public record ParticipantResponse(Long id, String name) {
    public static ParticipantResponse from(Participant p) {
        return new ParticipantResponse(p.getId(), p.getName());
    }
}
