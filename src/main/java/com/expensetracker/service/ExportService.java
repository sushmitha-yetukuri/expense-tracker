package com.expensetracker.service;

import com.expensetracker.entity.User;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.repository.IncomeRepository;
import com.expensetracker.util.CsvExportUtil;
import com.expensetracker.util.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ExportService {

    private final ExpenseRepository expenseRepository;
    private final IncomeRepository incomeRepository;
    private final CurrentUserProvider currentUserProvider;

    public byte[] exportExpensesCsv(LocalDate start, LocalDate end, Authentication authentication) throws IOException {
        User user = currentUserProvider.resolve(authentication);
        LocalDate rangeStart = start != null ? start : LocalDate.of(2000, 1, 1);
        LocalDate rangeEnd = end != null ? end : LocalDate.now();
        return CsvExportUtil.expensesToCsv(
                expenseRepository.findByUserIdAndDateBetween(user.getId(), rangeStart, rangeEnd));
    }

    public byte[] exportIncomeCsv(LocalDate start, LocalDate end, Authentication authentication) throws IOException {
        User user = currentUserProvider.resolve(authentication);
        LocalDate rangeStart = start != null ? start : LocalDate.of(2000, 1, 1);
        LocalDate rangeEnd = end != null ? end : LocalDate.now();
        return CsvExportUtil.incomeToCsv(
                incomeRepository.findByUserIdAndDateBetween(user.getId(), rangeStart, rangeEnd));
    }
}
