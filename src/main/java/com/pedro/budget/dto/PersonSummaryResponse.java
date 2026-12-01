package com.pedro.budget.dto;

import com.pedro.budget.entity.Person;

import java.util.List;
import java.util.UUID;

public record PersonSummaryResponse(
        UUID id,
        String name,
        String email,
        String relationship,
        Long transactionsCount,
        Long totalIncome,
        Long totalExpense,
        Long totalCreditExpense,
        Long totalAmount
) {
}

