package com.expensetracker.service;

import com.expensetracker.dto.IncomeRequest;
import com.expensetracker.dto.IncomeResponse;
import com.expensetracker.dto.PagedResponse;
import com.expensetracker.entity.Category;
import com.expensetracker.entity.Income;
import com.expensetracker.entity.User;
import com.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.repository.IncomeRepository;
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
public class IncomeService {

    private final IncomeRepository incomeRepository;
    private final CategoryService categoryService;
    private final CurrentUserProvider currentUserProvider;

    @Transactional
    public IncomeResponse create(IncomeRequest request, Authentication authentication) {
        User user = currentUserProvider.resolve(authentication);
        Category category = categoryService.findEntityById(request.getCategoryId());

        Income income = Income.builder()
                .user(user)
                .category(category)
                .amount(request.getAmount())
                .description(request.getDescription())
                .date(request.getDate())
                .build();

        return toResponse(incomeRepository.save(income));
    }

    @Transactional
    public IncomeResponse update(Long id, IncomeRequest request, Authentication authentication) {
        Income income = findOwnedEntity(id, authentication);
        Category category = categoryService.findEntityById(request.getCategoryId());

        income.setCategory(category);
        income.setAmount(request.getAmount());
        income.setDescription(request.getDescription());
        if (request.getDate() != null) income.setDate(request.getDate());

        return toResponse(incomeRepository.save(income));
    }

    @Transactional
    public void delete(Long id, Authentication authentication) {
        incomeRepository.delete(findOwnedEntity(id, authentication));
    }

    public IncomeResponse getById(Long id, Authentication authentication) {
        return toResponse(findOwnedEntity(id, authentication));
    }

    public PagedResponse<IncomeResponse> search(Long categoryId, LocalDate startDate, LocalDate endDate,
                                                 Authentication authentication, Pageable pageable) {
        User user = currentUserProvider.resolve(authentication);
        Page<Income> page = incomeRepository.search(user.getId(), categoryId, startDate, endDate, pageable);
        return toPagedResponse(page);
    }

    private Income findOwnedEntity(Long id, Authentication authentication) {
        User user = currentUserProvider.resolve(authentication);
        Income income = incomeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Income not found with id: " + id));

        if (!income.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Income not found with id: " + id);
        }
        return income;
    }

    private IncomeResponse toResponse(Income i) {
        return IncomeResponse.builder()
                .id(i.getId())
                .categoryId(i.getCategory().getId())
                .categoryName(i.getCategory().getName())
                .amount(i.getAmount())
                .description(i.getDescription())
                .date(i.getDate())
                .createdAt(i.getCreatedAt())
                .build();
    }

    private PagedResponse<IncomeResponse> toPagedResponse(Page<Income> page) {
        return PagedResponse.<IncomeResponse>builder()
                .content(page.getContent().stream().map(this::toResponse).toList())
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }
}
