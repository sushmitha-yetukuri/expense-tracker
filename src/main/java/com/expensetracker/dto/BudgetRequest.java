package com.expensetracker.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BudgetRequest {

    @NotNull(message = "categoryId is required")
    private Long categoryId;

    @NotNull(message = "monthlyLimit is required")
    @DecimalMin(value = "0.01", message = "monthlyLimit must be greater than 0")
    private BigDecimal monthlyLimit;

    /** Format "yyyy-MM", e.g. "2026-07". Defaults to the current month if omitted. */
    @Pattern(regexp = "\\d{4}-\\d{2}", message = "month must be in yyyy-MM format")
    private String month;
}
