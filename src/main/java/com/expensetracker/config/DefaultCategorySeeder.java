package com.expensetracker.config;

import com.expensetracker.entity.Category;
import com.expensetracker.entity.CategoryType;
import com.expensetracker.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DefaultCategorySeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;

    private static final List<String> DEFAULT_EXPENSE_CATEGORIES =
            List.of("Food", "Transport", "Housing", "Utilities", "Entertainment", "Health", "Shopping", "Other");

    private static final List<String> DEFAULT_INCOME_CATEGORIES =
            List.of("Salary", "Freelance", "Investment", "Gift", "Other");

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0) {
            return;
        }

        DEFAULT_EXPENSE_CATEGORIES.forEach(name -> categoryRepository.save(
                Category.builder().name(name).type(CategoryType.EXPENSE).owner(null).build()));

        DEFAULT_INCOME_CATEGORIES.forEach(name -> categoryRepository.save(
                Category.builder().name(name).type(CategoryType.INCOME).owner(null).build()));
    }
}
