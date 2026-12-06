package com.example.split_bill.service.impl;

import com.example.split_bill.exception.custom.InvalidRequestException;
import com.example.split_bill.exception.custom.ResourceNotFoundException;
import com.example.split_bill.model.DTO.patch.PatchExpenseRequest;
import com.example.split_bill.model.DTO.request.CreateExpenseRequest;
import com.example.split_bill.model.DTO.request.UpdateExpenseRequest;
import com.example.split_bill.model.DTO.response.ExpenseResponse;
import com.example.split_bill.model.entity.Expense;
import com.example.split_bill.model.entity.Group;
import com.example.split_bill.model.entity.Participant;
import com.example.split_bill.model.entity.Payment;
import com.example.split_bill.model.response.*;
import com.example.split_bill.repository.ExpenseRepository;
import com.example.split_bill.repository.GroupRepository;
import com.example.split_bill.repository.ParticipantRepository;
import com.example.split_bill.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExpenseServiceImpl implements ExpenseService {
    @Value("${github.username}")
    private String username;

    private final ExpenseRepository expenseRepository;
    private final GroupRepository groupRepository;
    private final ParticipantRepository participantRepository;

    @Override
    @Transactional
    public ResponseEntity<DataResponse<ExpenseResponse>> create(Long groupId, CreateExpenseRequest req) {
        Group group = groupRepository.findByIdWithParticipants(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));
        Participant paidBy = participantRepository.findById(req.getPaidBy())
                .orElseThrow(() -> new ResourceNotFoundException("Participant not found: " + req.getPaidBy()));

        if (group.getParticipants().stream().noneMatch(p -> p.getId().equals(paidBy.getId())))
            throw new InvalidRequestException("paidBy participant is not a member of this group");

        Expense e = new Expense();
        e.setName(req.getName());
        e.setCategory(req.getCategory());
        e.setGroup(group);
        e.setPaidBy(paidBy);
        e.setAmount(req.getAmount());
        e.setServiceChargePct(asciiToDecimal(username) % 10);
        e.setServiceCharge(calculateServiceCharge(req.getAmount(), e.getServiceChargePct()));
        e.setTotalAmount(req.getAmount().add(e.getServiceCharge()));

        BigDecimal initial;
        if (req.getInitialPaymentAmount() != null) {
            if (req.getInitialPaymentAmount().compareTo(BigDecimal.ZERO) <= 0)
                throw new InvalidRequestException("Initial payment amount must be positive");
            if (req.getInitialPaymentAmount().compareTo(e.getTotalAmount()) > 0)
                throw new InvalidRequestException("Initial payment amount cannot exceed expense amount");
            initial = req.getInitialPaymentAmount();
        } else {
            int n = group.getParticipants().size();
            if (n == 0) throw new InvalidRequestException("Group has no participants");
            initial = e.getTotalAmount().divide(BigDecimal.valueOf(n), 2, RoundingMode.HALF_UP);
        }

        Payment p = new Payment();
        p.setExpense(e);
        p.setPaidBy(paidBy);
        p.setAmount(initial);
        e.getPayments().add(p);

        return Responses.created(ExpenseResponse.from(expenseRepository.save(e)));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<AllDataResponse<ExpenseResponse>> list(Long groupId, String category) {
        List<Expense> expenses = (groupId == null)
                ? expenseRepository.findAllWithDetails()
                : expenseRepository.findByGroupIdAndCategoryWithDetails(groupId, category);
        return Responses.fetchedList(expenses.stream().map(ExpenseResponse::from).toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<DataResponse<ExpenseResponse>> findById(Long id) {
        Expense e = expenseRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResponseMessage.DATA_NOT_FOUND));
        return Responses.fetched(ExpenseResponse.from(e));
    }

    @Override
    @Transactional
    public ResponseEntity<DataResponse<ExpenseResponse>> update(Long id, UpdateExpenseRequest req) {
        Expense e = expenseRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResponseMessage.DATA_NOT_FOUND));
        Participant paidBy = participantRepository.findById(req.getPaidBy())
                .orElseThrow(() -> new ResourceNotFoundException("Participant not found: " + req.getPaidBy()));

        if (e.getGroup().getParticipants().stream().noneMatch(p -> p.getId().equals(paidBy.getId())))
            throw new InvalidRequestException("paidBy participant is not a member of this group");

        BigDecimal paid = e.getPayments().stream()
                .map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (req.getAmount().compareTo(paid) < 0)
            throw new InvalidRequestException("Amount cannot be lower than already-paid total: " + paid);

        e.setName(req.getName());
        e.setPaidBy(paidBy);
        e.setAmount(req.getAmount());
        return Responses.updated(ExpenseResponse.from(expenseRepository.save(e)));
    }

    @Override
    @Transactional
    public ResponseEntity<DataResponse<ExpenseResponse>> patch(Long id, PatchExpenseRequest req) {
        Expense e = expenseRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResponseMessage.DATA_NOT_FOUND));

        if (req.getName() != null) e.setName(req.getName());

        if (req.getPaidBy() != null) {
            Participant paidBy = participantRepository.findById(req.getPaidBy())
                    .orElseThrow(() -> new ResourceNotFoundException("Participant not found: " + req.getPaidBy()));
            if (e.getGroup().getParticipants().stream().noneMatch(p -> p.getId().equals(paidBy.getId())))
                throw new InvalidRequestException("paidBy participant is not a member of this group");
            e.setPaidBy(paidBy);
        }

        if (req.getAmount() != null) {
            BigDecimal paid = e.getPayments().stream()
                    .map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            if (req.getAmount().compareTo(paid) < 0)
                throw new InvalidRequestException("Amount cannot be lower than already-paid total: " + paid);
            e.setAmount(req.getAmount());
        }

        return Responses.updated(ExpenseResponse.from(expenseRepository.save(e)));
    }

    @Override
    @Transactional
    public ResponseEntity<DefaultResponse> delete(Long id) {
        Expense e = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResponseMessage.DATA_NOT_FOUND));
        expenseRepository.delete(e);
        return Responses.deleted();
    }

    public static int asciiToDecimal(String username) {
        if (username == null || username.isEmpty()) return 0;
        int total = 0;

        for (int i = 0; i < username.length(); i++) {
            total += username.charAt(i);
        }
        return total;
    }

    public static BigDecimal calculateServiceCharge(BigDecimal amount, int serviceChargePct) {

        return amount.multiply(BigDecimal.valueOf(serviceChargePct))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
