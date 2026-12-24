package com.krewtrip.expense.dto;

import com.krewtrip.enums.ExpenseCategory;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CreateExpenseRequest(
        @NotBlank
        @Size(max = 150)
        String title,

        String description,

        @NotNull
        @DecimalMin(value = "0.01")
        @Digits(integer = 10,fraction = 2)
        BigDecimal amount,

        @NotNull
        ExpenseCategory category,

        @NotNull
        LocalDate date,

        @NotNull
        @Size(min = 1)
        List<@Valid ExpenseSplitRequestDto> splits
) {
}
