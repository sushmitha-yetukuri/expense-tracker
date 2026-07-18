package com.expensetracker.controller;

import com.expensetracker.dto.BudgetRequest;
import com.expensetracker.dto.BudgetResponse;
import com.expensetracker.service.BudgetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budget")
@RequiredArgsConstructor
@Tag(name = "Budgets", description = "Set monthly spending limits per category and track them")
public class BudgetController {

    private final BudgetService budgetService;

    @PostMapping
    @Operation(summary = "Create a monthly budget limit for a category")
    public ResponseEntity<BudgetResponse> create(@Valid @RequestBody BudgetRequest request,
                                                  Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(budgetService.create(request, authentication));
    }

    @GetMapping
    @Operation(summary = "List budgets (and their spend-vs-limit status) for a given month, default current month")
    public ResponseEntity<List<BudgetResponse>> list(
            @RequestParam(required = false) String month,
            Authentication authentication) {
        return ResponseEntity.ok(budgetService.listForMonth(month, authentication));
    }
}
