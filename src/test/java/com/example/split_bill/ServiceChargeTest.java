package com.example.split_bill;

import com.example.split_bill.service.impl.ExpenseServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class ServiceChargeTest {
    @Test
    @DisplayName("service charge for username 'fathonihirzin' on 500 → pct=5, charge=25.00")
    void serviceCharge_whenUsernameIsAlice_shouldBeZeroPercent() {
        String username = "fathonihirzin";
        BigDecimal amount = new BigDecimal("500.00");

        int pct = ExpenseServiceImpl.asciiToDecimal(username) % 10;
        BigDecimal charge = ExpenseServiceImpl.calculateServiceCharge(amount, pct);

        assertThat(pct).isEqualTo(5);
        assertThat(charge).isEqualByComparingTo("25.00");
    }

    @Test
    @DisplayName("service charge for username 'bob' on 500 → pct=7, charge=35.00")
    void serviceCharge_whenUsernameIsBob_shouldBeSevenPercent() {
        String username = "bob";
        BigDecimal amount = new BigDecimal("500.00");

        int pct = ExpenseServiceImpl.asciiToDecimal(username) % 10;
        BigDecimal charge = ExpenseServiceImpl.calculateServiceCharge(amount, pct);

        assertThat(pct).isEqualTo(7);
        assertThat(charge).isEqualByComparingTo("35.00");
    }
}
