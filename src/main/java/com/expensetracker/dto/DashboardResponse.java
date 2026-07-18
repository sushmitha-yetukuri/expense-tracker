package com.expensetracker.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardResponse {
    private String period;              // e.g. "2026-07" (current month)
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal netBalance;
    private Map<String, BigDecimal> expenseByCategory;
    private List<BudgetAlert> budgetAlerts;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BudgetAlert {
        private String categoryName;
        private BigDecimal monthlyLimit;
        private BigDecimal spent;
        private double percentUsed;
        private String level; // "WARNING" (>=80%) or "EXCEEDED" (>=100%)
    }
}
