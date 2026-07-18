package com.expensetracker.service;

import com.expensetracker.dto.BudgetRequest;
import com.expensetracker.dto.BudgetResponse;
import com.expensetracker.entity.Budget;
import com.expensetracker.entity.Category;
import com.expensetracker.entity.User;
import com.expensetracker.exception.DuplicateResourceException;
import com.expensetracker.repository.BudgetRepository;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.util.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final ExpenseRepository expenseRepository;
    private final CategoryService categoryService;
    private final CurrentUserProvider currentUserProvider;

    @Transactional
    public BudgetResponse create(BudgetRequest request, Authentication authentication) {
        User user = currentUserProvider.resolve(authentication);
        Category category = categoryService.findEntityById(request.getCategoryId());
        String month = request.getMonth() != null ? request.getMonth() : YearMonth.now().toString();

        budgetRepository.findByUserIdAndCategoryIdAndMonth(user.getId(), category.getId(), month)
                .ifPresent(b -> {
                    throw new DuplicateResourceException(
                            "A budget for this category already exists for " + month);
                });

        Budget budget = Budget.builder()
                .user(user)
                .category(category)
                .monthlyLimit(request.getMonthlyLimit())
                .month(month)
                .build();

        return toResponse(budgetRepository.save(budget), user.getId());
    }

    public List<BudgetResponse> listForMonth(String month, Authentication authentication) {
        User user = currentUserProvider.resolve(authentication);
        String targetMonth = month != null ? month : YearMonth.now().toString();
        return budgetRepository.findByUserIdAndMonth(user.getId(), targetMonth)
                .stream().map(b -> toResponse(b, user.getId())).toList();
    }

    private BudgetResponse toResponse(Budget budget, Long userId) {
        YearMonth ym = YearMonth.parse(budget.getMonth());
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        BigDecimal spent = expenseRepository.sumByUserAndCategoryAndDateRange(
                userId, budget.getCategory().getId(), start, end);

        BigDecimal remaining = budget.getMonthlyLimit().subtract(spent);
        double percentUsed = budget.getMonthlyLimit().compareTo(BigDecimal.ZERO) > 0
                ? spent.divide(budget.getMonthlyLimit(), 4, RoundingMode.HALF_UP).doubleValue() * 100
                : 0;

        return BudgetResponse.builder()
                .id(budget.getId())
                .categoryId(budget.getCategory().getId())
                .categoryName(budget.getCategory().getName())
                .monthlyLimit(budget.getMonthlyLimit())
                .month(budget.getMonth())
                .spentSoFar(spent)
                .remaining(remaining)
                .exceeded(remaining.compareTo(BigDecimal.ZERO) < 0)
                .percentUsed(percentUsed)
                .build();
    }
}
