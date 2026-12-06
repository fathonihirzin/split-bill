package com.example.split_bill.controller;

import com.example.split_bill.model.DTO.patch.PatchGroupRequest;
import com.example.split_bill.model.DTO.request.GroupRequest;
import com.example.split_bill.model.DTO.response.GroupResponse;
import com.example.split_bill.model.response.AllDataResponse;
import com.example.split_bill.model.response.DataResponse;
import com.example.split_bill.model.response.DefaultResponse;
import com.example.split_bill.service.GroupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService service;

    @PostMapping
    public ResponseEntity<DataResponse<GroupResponse>> create(@Valid @RequestBody GroupRequest r) {
        return service.create(r);
    }

    @GetMapping
    public ResponseEntity<AllDataResponse<GroupResponse>> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DataResponse<GroupResponse>> get(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DataResponse<GroupResponse>> update(@PathVariable Long id,
                                                              @Valid @RequestBody GroupRequest r) {
        return service.update(id, r);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DataResponse<GroupResponse>> patch(@PathVariable Long id,
                                                             @Valid @RequestBody PatchGroupRequest r) {
        return service.patch(id, r);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<DefaultResponse> delete(@PathVariable Long id) {
        return service.delete(id);
    }
}
