package com.example.split_bill.service.impl;

import com.example.split_bill.exception.custom.ResourceNotFoundException;
import com.example.split_bill.helper.ExpenseSettlementCalculator;
import com.example.split_bill.model.DTO.response.ExpenseSettlement;
import com.example.split_bill.model.DTO.response.PaymentResponse;
import com.example.split_bill.model.DTO.response.PendingContribution;
import com.example.split_bill.model.entity.Expense;
import com.example.split_bill.model.response.AllDataResponse;
import com.example.split_bill.model.response.Responses;
import com.example.split_bill.repository.ExpenseRepository;
import com.example.split_bill.repository.GroupRepository;
import com.example.split_bill.service.SettlementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SettlementServiceImpl implements SettlementService {

    private final GroupRepository groupRepository;
    private final ExpenseRepository expenseRepository;

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<AllDataResponse<ExpenseSettlement>> calculate(Long groupId) {
        groupRepository.findByIdWithParticipants(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        List<Expense> expenses = expenseRepository.findByGroupIdWithDetails(groupId);

        List<ExpenseSettlement> result = expenses.stream().map(e -> {
            BigDecimal paid      = ExpenseSettlementCalculator.paidAmount(e);
            BigDecimal remaining = ExpenseSettlementCalculator.remaining(e);
            BigDecimal perPerson = ExpenseSettlementCalculator.perPersonSuggestion(e);

            List<PendingContribution> pending = ExpenseSettlementCalculator
                    .pendingContributors(e).stream()
                    .map(p -> new PendingContribution(p.getId(), p.getName(), perPerson))
                    .toList();

            return new ExpenseSettlement(
                    e.getId(), e.getName(),
                    e.getPaidBy().getId(), e.getPaidBy().getName(),
                    e.getAmount(), e.getServiceChargePct(), e.getServiceCharge(), e.getTotalAmount(), paid, remaining,
                    ExpenseSettlementCalculator.status(e),
                    e.getPayments().stream().map(PaymentResponse::from).toList(),
                    pending);
        }).toList();

        return Responses.fetchedList(result);
    }
}
