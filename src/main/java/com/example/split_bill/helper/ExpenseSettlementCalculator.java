package com.example.split_bill.helper;

import com.example.split_bill.model.entity.Expense;
import com.example.split_bill.model.entity.Participant;
import com.example.split_bill.model.entity.Payment;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

public final class ExpenseSettlementCalculator {
    private ExpenseSettlementCalculator() {
    }

    public static BigDecimal paidAmount(Expense e) {
        return e.getPayments().stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static BigDecimal remaining(Expense e) {
        BigDecimal r = e.getTotalAmount().subtract(paidAmount(e));
        return r.signum() < 0 ? BigDecimal.ZERO : r;
    }

    public static ExpenseStatus status(Expense e) {
        return remaining(e).signum() == 0 ? ExpenseStatus.PAID : ExpenseStatus.DEBT;
    }

    public static List<Participant> pendingContributors(Expense e) {
        Set<Long> contributed = e.getPayments().stream()
                .map(p -> p.getPaidBy().getId())
                .collect(Collectors.toSet());
        return e.getGroup().getParticipants().stream()
                .filter(p -> !contributed.contains(p.getId()))
                .sorted(Comparator.comparing(Participant::getId))
                .toList();
    }

    public static BigDecimal perPersonSuggestion(Expense e) {
        BigDecimal rem = remaining(e);
        if (rem.signum() == 0) return BigDecimal.ZERO;
        List<Participant> pending = pendingContributors(e);
        if (pending.isEmpty()) return BigDecimal.ZERO;
        return rem.divide(BigDecimal.valueOf(pending.size()), 2, RoundingMode.HALF_UP);
    }
}
