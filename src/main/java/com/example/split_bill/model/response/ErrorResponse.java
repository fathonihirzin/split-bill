package com.example.split_bill.model.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class ErrorResponse {
    String result;
    String detail;
    int code;
    List<String> errors;
}
