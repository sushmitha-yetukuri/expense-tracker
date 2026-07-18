package com.expensetracker.service;

import com.expensetracker.dto.DashboardResponse;
import com.expensetracker.entity.Budget;
import com.expensetracker.entity.User;
import com.expensetracker.repository.BudgetRepository;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.repository.IncomeRepository;
import com.expensetracker.util.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final double WARNING_THRESHOLD = 80.0;

    private final ExpenseRepository expenseRepository;
    private final IncomeRepository incomeRepository;
    private final BudgetRepository budgetRepository;
    private final CurrentUserProvider currentUserProvider;

    public DashboardResponse getDashboard(Authentication authentication) {
        User user = currentUserProvider.resolve(authentication);

        YearMonth currentMonth = YearMonth.now();
        LocalDate start = currentMonth.atDay(1);
        LocalDate end = currentMonth.atEndOfMonth();

        BigDecimal totalIncome = incomeRepository.sumByUserAndDateRange(user.getId(), start, end);
        BigDecimal totalExpense = expenseRepository.sumByUserAndDateRange(user.getId(), start, end);
        BigDecimal netBalance = totalIncome.subtract(totalExpense);

        Map<String, BigDecimal> expenseByCategory = new LinkedHashMap<>();
        expenseRepository.sumGroupedByCategory(user.getId(), start, end)
                .forEach(row -> expenseByCategory.put(row.getCategoryName(), row.getTotal()));

        List<Budget> budgets = budgetRepository.findByUserIdAndMonth(user.getId(), currentMonth.toString());
        List<DashboardResponse.BudgetAlert> alerts = budgets.stream()
                .map(budget -> buildAlert(user.getId(), budget, start, end))
                .filter(alert -> alert.getPercentUsed() >= WARNING_THRESHOLD)
                .toList();

        return DashboardResponse.builder()
                .period(currentMonth.toString())
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .netBalance(netBalance)
                .expenseByCategory(expenseByCategory)
                .budgetAlerts(alerts)
                .build();
    }

    private DashboardResponse.BudgetAlert buildAlert(Long userId, Budget budget, LocalDate start, LocalDate end) {
        BigDecimal spent = expenseRepository.sumByUserAndCategoryAndDateRange(
                userId, budget.getCategory().getId(), start, end);

        double percentUsed = budget.getMonthlyLimit().compareTo(BigDecimal.ZERO) > 0
                ? spent.divide(budget.getMonthlyLimit(), 4, RoundingMode.HALF_UP).doubleValue() * 100
                : 0;

        return DashboardResponse.BudgetAlert.builder()
                .categoryName(budget.getCategory().getName())
                .monthlyLimit(budget.getMonthlyLimit())
                .spent(spent)
                .percentUsed(percentUsed)
                .level(percentUsed >= 100 ? "EXCEEDED" : "WARNING")
                .build();
    }
}
