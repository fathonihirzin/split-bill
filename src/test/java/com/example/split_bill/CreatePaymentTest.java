package com.example.split_bill;

import com.example.split_bill.exception.custom.InvalidRequestException;
import com.example.split_bill.model.DTO.request.PaymentRequest;
import com.example.split_bill.model.entity.Expense;
import com.example.split_bill.model.entity.Group;
import com.example.split_bill.model.entity.Participant;
import com.example.split_bill.model.entity.Payment;
import com.example.split_bill.repository.ExpenseRepository;
import com.example.split_bill.repository.ParticipantRepository;
import com.example.split_bill.repository.PaymentRepository;
import com.example.split_bill.service.impl.PaymentServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.Optional;

import static com.example.split_bill.helper.TestFixtures.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreatePaymentTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private ParticipantRepository participantRepository;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    @Test
    @DisplayName("create payment: 201 and payment persisted when payer is in the group")
    void createPayment_whenPayerInGroup_shouldReturn201AndPersist() {
        // Alice owns the expense, Bob is in the group → Bob can pay.
        Participant alice = participant(1L, "Alice");
        Participant bob   = participant(2L, "Bob");
        Group group       = group(1L, "Trip", alice, bob);
        Expense expense   = expense(10L, "Dinner", group, alice, "500.00");
        expense.getPayments().add(payment(100L, expense, alice, "125.00"));   // remaining = 375

        PaymentRequest req = new PaymentRequest(10L, 2L, new BigDecimal("100.00"));

        when(expenseRepository.findByIdWithDetails(10L)).thenReturn(Optional.of(expense));
        when(participantRepository.findById(2L)).thenReturn(Optional.of(bob));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> {
            Payment p = inv.getArgument(0);
            p.setId(101L);
            return p;
        });

        var response = paymentService.create(req);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().getData().amount()).isEqualByComparingTo("100.00");
        assertThat(response.getBody().getData().paidByParticipantId()).isEqualTo(2L);
        assertThat(response.getBody().getData().paidByParticipantName()).isEqualTo("Bob");

        ArgumentCaptor<Payment> captor = ArgumentCaptor.forClass(Payment.class);
        verify(paymentRepository).save(captor.capture());
        assertThat(captor.getValue().getAmount()).isEqualByComparingTo("100.00");
        assertThat(captor.getValue().getPaidBy().getId()).isEqualTo(2L);
        assertThat(captor.getValue().getExpense()).isSameAs(expense);
    }

    @Test
    @DisplayName("create payment: throws InvalidRequestException when payer is not in the group")
    void createPayment_whenPayerNotInGroup_shouldThrowInvalidRequest() {
        Participant alice = participant(1L, "Alice");
        Participant dave  = participant(4L, "Dave");
        Group group       = group(1L, "Trip", alice);
        Expense expense   = expense(10L, "Dinner", group, alice, "500.00");
        expense.getPayments().add(payment(100L, expense, alice, "125.00"));

        PaymentRequest req = new PaymentRequest(10L, 4L, new BigDecimal("100.00"));

        when(expenseRepository.findByIdWithDetails(10L)).thenReturn(Optional.of(expense));
        when(participantRepository.findById(4L)).thenReturn(Optional.of(dave));

        assertThatThrownBy(() -> paymentService.create(req))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("not a member");

        verify(paymentRepository, never()).save(any());
    }
}
