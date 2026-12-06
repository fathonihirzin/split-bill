package com.example.split_bill.service;

import com.example.split_bill.model.DTO.patch.PatchGroupRequest;
import com.example.split_bill.model.DTO.request.GroupRequest;
import com.example.split_bill.model.DTO.response.GroupResponse;
import com.example.split_bill.model.response.AllDataResponse;
import com.example.split_bill.model.response.DataResponse;
import com.example.split_bill.model.response.DefaultResponse;
import org.springframework.http.ResponseEntity;

public interface GroupService {
    ResponseEntity<DataResponse<GroupResponse>> create(GroupRequest req);
    ResponseEntity<AllDataResponse<GroupResponse>> list();
    ResponseEntity<DataResponse<GroupResponse>> findById(Long id);
    ResponseEntity<DataResponse<GroupResponse>> update(Long id, GroupRequest req);
    ResponseEntity<DataResponse<GroupResponse>> patch(Long id, PatchGroupRequest req);
    ResponseEntity<DefaultResponse> delete(Long id);
}
