package com.example.split_bill;

import com.example.split_bill.model.DTO.request.CreateExpenseRequest;
import com.example.split_bill.model.entity.Expense;
import com.example.split_bill.model.entity.Group;
import com.example.split_bill.model.entity.Participant;
import com.example.split_bill.repository.ExpenseRepository;
import com.example.split_bill.repository.GroupRepository;
import com.example.split_bill.repository.ParticipantRepository;
import com.example.split_bill.service.impl.ExpenseServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static com.example.split_bill.helper.TestFixtures.group;
import static com.example.split_bill.helper.TestFixtures.participant;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateExpenseTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private GroupRepository groupRepository;

    @Mock
    private ParticipantRepository participantRepository;

    @InjectMocks
    private ExpenseServiceImpl expenseService;

    @BeforeEach
    void setUp() {
        // "bob" → 7% service charge
        ReflectionTestUtils.setField(expenseService, "username", "bob");
    }

    @Test
    @DisplayName("create with initialPaymentAmount: uses the supplied amount")
    void createExpense_whenInitialPaymentProvided_shouldUseSuppliedAmount() {
        Participant alice   = participant(1L, "Alice");
        Participant bob     = participant(2L, "Bob");
        Participant charlie = participant(3L, "Charlie");
        Participant dave    = participant(4L, "Dave");
        Group group         = group(1L, "Trip", alice, bob, charlie, dave);

        CreateExpenseRequest req = new CreateExpenseRequest(
                "Dinner", "Food", 1L, new BigDecimal("500.00"), new BigDecimal("200.00"));

        when(groupRepository.findByIdWithParticipants(1L)).thenReturn(Optional.of(group));
        when(participantRepository.findById(1L)).thenReturn(Optional.of(alice));
        when(expenseRepository.save(any(Expense.class))).thenAnswer(inv -> {
            Expense e = inv.getArgument(0);
            e.setId(10L);
            return e;
        });

        var response = expenseService.create(1L, req);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ArgumentCaptor<Expense> captor = ArgumentCaptor.forClass(Expense.class);
        verify(expenseRepository).save(captor.capture());
        Expense saved = captor.getValue();

        assertThat(saved.getAmount()).isEqualByComparingTo("500.00");
        assertThat(saved.getServiceChargePct()).isEqualTo(7);
        assertThat(saved.getServiceCharge()).isEqualByComparingTo("35.00");
        assertThat(saved.getTotalAmount()).isEqualByComparingTo("535.00");
        assertThat(saved.getPayments()).hasSize(1);
        assertThat(saved.getPayments().get(0).getAmount())
                .isEqualByComparingTo("200.00");
        assertThat(saved.getPayments().get(0).getPaidBy().getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("create without initialPaymentAmount: defaults to totalAmount / N")
    void createExpense_whenNoInitialPayment_shouldDefaultToTotalAmountSplit() {
        Participant alice   = participant(1L, "Alice");
        Participant bob     = participant(2L, "Bob");
        Participant charlie = participant(3L, "Charlie");
        Participant dave    = participant(4L, "Dave");
        Group group         = group(1L, "Trip", alice, bob, charlie, dave);

        CreateExpenseRequest req = new CreateExpenseRequest(
                "Dinner", "Food", 1L, new BigDecimal("500.00"), null);

        when(groupRepository.findByIdWithParticipants(1L)).thenReturn(Optional.of(group));
        when(participantRepository.findById(1L)).thenReturn(Optional.of(alice));
        when(expenseRepository.save(any(Expense.class))).thenAnswer(inv -> {
            Expense e = inv.getArgument(0);
            e.setId(10L);
            return e;
        });

        var response = expenseService.create(1L, req);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ArgumentCaptor<Expense> captor = ArgumentCaptor.forClass(Expense.class);
        verify(expenseRepository).save(captor.capture());
        Expense saved = captor.getValue();

        assertThat(saved.getTotalAmount()).isEqualByComparingTo("535.00");
        assertThat(saved.getPayments()).hasSize(1);
        assertThat(saved.getPayments().get(0).getAmount())
                .isEqualByComparingTo("133.75");
    }
}
