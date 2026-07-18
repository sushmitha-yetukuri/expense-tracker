package com.expensetracker.service;

import com.expensetracker.dto.ExpenseRequest;
import com.expensetracker.dto.ExpenseResponse;
import com.expensetracker.dto.PagedResponse;
import com.expensetracker.entity.Category;
import com.expensetracker.entity.Expense;
import com.expensetracker.entity.User;
import com.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.util.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategoryService categoryService;
    private final CurrentUserProvider currentUserProvider;

    @Transactional
    public ExpenseResponse create(ExpenseRequest request, Authentication authentication) {
        User user = currentUserProvider.resolve(authentication);
        Category category = categoryService.findEntityById(request.getCategoryId());

        Expense expense = Expense.builder()
                .user(user)
                .category(category)
                .amount(request.getAmount())
                .description(request.getDescription())
                .date(request.getDate())
                .build();

        return toResponse(expenseRepository.save(expense));
    }

    @Transactional
    public ExpenseResponse update(Long id, ExpenseRequest request, Authentication authentication) {
        Expense expense = findOwnedEntity(id, authentication);
        Category category = categoryService.findEntityById(request.getCategoryId());

        expense.setCategory(category);
        expense.setAmount(request.getAmount());
        expense.setDescription(request.getDescription());
        if (request.getDate() != null) expense.setDate(request.getDate());

        return toResponse(expenseRepository.save(expense));
    }

    @Transactional
    public void delete(Long id, Authentication authentication) {
        expenseRepository.delete(findOwnedEntity(id, authentication));
    }

    public ExpenseResponse getById(Long id, Authentication authentication) {
        return toResponse(findOwnedEntity(id, authentication));
    }

    public PagedResponse<ExpenseResponse> search(Long categoryId, LocalDate startDate, LocalDate endDate,
                                                  Authentication authentication, Pageable pageable) {
        User user = currentUserProvider.resolve(authentication);
        Page<Expense> page = expenseRepository.search(user.getId(), categoryId, startDate, endDate, pageable);
        return toPagedResponse(page);
    }

    private Expense findOwnedEntity(Long id, Authentication authentication) {
        User user = currentUserProvider.resolve(authentication);
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + id));

        if (!expense.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Expense not found with id: " + id);
        }
        return expense;
    }

    private ExpenseResponse toResponse(Expense e) {
        return ExpenseResponse.builder()
                .id(e.getId())
                .categoryId(e.getCategory().getId())
                .categoryName(e.getCategory().getName())
                .amount(e.getAmount())
                .description(e.getDescription())
                .date(e.getDate())
                .createdAt(e.getCreatedAt())
                .build();
    }

    private PagedResponse<ExpenseResponse> toPagedResponse(Page<Expense> page) {
        return PagedResponse.<ExpenseResponse>builder()
                .content(page.getContent().stream().map(this::toResponse).toList())
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }
}
