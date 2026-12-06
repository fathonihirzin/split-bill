package com.example.split_bill.model.DTO.patch;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatchGroupRequest {
    @Size(min = 1, max = 255)
    private String name;

    private List<Long> participantIds;
}
