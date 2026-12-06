package com.example.split_bill.service.impl;

import com.example.split_bill.exception.custom.InvalidRequestException;
import com.example.split_bill.exception.custom.ResourceNotFoundException;
import com.example.split_bill.helper.ExpenseSettlementCalculator;
import com.example.split_bill.model.DTO.request.PaymentRequest;
import com.example.split_bill.model.DTO.response.PaymentResponse;
import com.example.split_bill.model.entity.Expense;
import com.example.split_bill.model.entity.Participant;
import com.example.split_bill.model.entity.Payment;
import com.example.split_bill.model.response.AllDataResponse;
import com.example.split_bill.model.response.DataResponse;
import com.example.split_bill.model.response.DefaultResponse;
import com.example.split_bill.model.response.Responses;
import com.example.split_bill.repository.ExpenseRepository;
import com.example.split_bill.repository.ParticipantRepository;
import com.example.split_bill.repository.PaymentRepository;
import com.example.split_bill.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final ExpenseRepository expenseRepository;
    private final ParticipantRepository participantRepository;

    @Override
    @Transactional
    public ResponseEntity<DataResponse<PaymentResponse>> create(PaymentRequest req) {
        Expense expense = expenseRepository.findByIdWithDetails(req.getExpenseId())
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));

        BigDecimal remaining = ExpenseSettlementCalculator.remaining(expense);
        if (remaining.signum() == 0)
            throw new InvalidRequestException("Expense is already fully paid");

        Participant payer = participantRepository.findById(req.getPaidBy())
                .orElseThrow(() -> new ResourceNotFoundException("Participant not found: " + req.getPaidBy()));

        if (expense.getGroup().getParticipants().stream().noneMatch(p -> p.getId().equals(payer.getId())))
            throw new InvalidRequestException("Payer is not a member of this expense's group");

        Payment p = new Payment();
        p.setExpense(expense);
        p.setPaidBy(payer);
        p.setAmount(req.getAmount());
        expense.getPayments().add(p);

        Payment saved = paymentRepository.save(p);
        return Responses.created(PaymentResponse.from(saved));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<AllDataResponse<PaymentResponse>> listByExpense(Long expenseId) {
        List<PaymentResponse> data = paymentRepository.findByExpenseIdWithParticipant(expenseId)
                .stream().map(PaymentResponse::from).toList();
        return Responses.fetchedList(data);
    }

    @Override
    @Transactional
    public ResponseEntity<DefaultResponse> delete(Long id) {
        Payment p = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
        paymentRepository.delete(p);
        return Responses.deleted();
    }
}
