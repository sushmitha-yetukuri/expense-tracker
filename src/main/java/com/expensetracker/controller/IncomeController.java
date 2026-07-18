package com.expensetracker.controller;

import com.expensetracker.dto.IncomeRequest;
import com.expensetracker.dto.IncomeResponse;
import com.expensetracker.dto.PagedResponse;
import com.expensetracker.service.IncomeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/income")
@RequiredArgsConstructor
@Tag(name = "Income", description = "Add, update, delete, and search income entries")
public class IncomeController {

    private final IncomeService incomeService;

    @PostMapping
    @Operation(summary = "Add a new income entry")
    public ResponseEntity<IncomeResponse> create(@Valid @RequestBody IncomeRequest request,
                                                  Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(incomeService.create(request, authentication));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an income entry by id")
    public ResponseEntity<IncomeResponse> getById(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(incomeService.getById(id, authentication));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an income entry")
    public ResponseEntity<IncomeResponse> update(@PathVariable Long id,
                                                  @Valid @RequestBody IncomeRequest request,
                                                  Authentication authentication) {
        return ResponseEntity.ok(incomeService.update(id, request, authentication));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an income entry")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        incomeService.delete(id, authentication);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(summary = "List/search income with pagination, sorting, category and date-range filtering")
    public ResponseEntity<PagedResponse<IncomeResponse>> list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            Authentication authentication) {

        Sort.Direction dir = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(dir, sortBy));

        return ResponseEntity.ok(incomeService.search(categoryId, startDate, endDate, authentication, pageable));
    }
}
