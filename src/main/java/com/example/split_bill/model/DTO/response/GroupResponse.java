package com.example.split_bill.model.DTO.response;

import com.example.split_bill.model.entity.Group;

import java.util.List;

public record GroupResponse(Long id, String name, List<ParticipantResponse> participants) {
    public static GroupResponse from(Group g) {
        return new GroupResponse(
                g.getId(),
                g.getName(),
                g.getParticipants().stream().map(ParticipantResponse::from).toList()
        );
    }
}
