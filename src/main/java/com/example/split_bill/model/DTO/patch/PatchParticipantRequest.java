package com.example.split_bill.model.DTO.patch;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatchParticipantRequest {
    @Size(min = 1, max = 255)
    private String name;
}
