package com.example.split_bill.helper;

import com.example.split_bill.model.entity.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public final class TestFixtures {

    private TestFixtures() {}

    public static Participant participant(Long id, String name) {
        Participant p = new Participant();
        p.setId(id);
        p.setName(name);
        return p;
    }

    public static Group group(Long id, String name, Participant... participants) {
        Group g = new Group();
        g.setId(id);
        g.setName(name);
        g.setParticipants(new ArrayList<>(List.of(participants)));
        return g;
    }

    public static Expense expense(Long id, String name, Group group, Participant paidBy, String amount) {
        return expense(id, name, group, paidBy, amount, 0, "General");
    }

    public static Expense expense(Long id, String name, Group group, Participant paidBy,
                                  String amount, int serviceChargePct, String category) {
        BigDecimal amt = new BigDecimal(amount);
        BigDecimal sc  = amt.multiply(BigDecimal.valueOf(serviceChargePct))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        Expense e = new Expense();
        e.setId(id);
        e.setName(name);
        e.setCategory(category);
        e.setGroup(group);
        e.setPaidBy(paidBy);
        e.setAmount(amt);
        e.setServiceChargePct(serviceChargePct);
        e.setServiceCharge(sc);
        e.setTotalAmount(amt.add(sc));
        e.setPayments(new ArrayList<>());
        return e;
    }

    public static Payment payment(Long id, Expense expense, Participant paidBy, String amount) {
        Payment p = new Payment();
        p.setId(id);
        p.setExpense(expense);
        p.setPaidBy(paidBy);
        p.setAmount(new BigDecimal(amount));
        return p;
    }
}