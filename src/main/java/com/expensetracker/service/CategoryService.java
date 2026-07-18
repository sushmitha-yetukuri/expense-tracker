package com.expensetracker.service;

import com.expensetracker.dto.CategoryRequest;
import com.expensetracker.dto.CategoryResponse;
import com.expensetracker.entity.Category;
import com.expensetracker.entity.User;
import com.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.util.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CurrentUserProvider currentUserProvider;

    @Transactional
    public CategoryResponse create(CategoryRequest request, Authentication authentication) {
        User owner = currentUserProvider.resolve(authentication);

        Category category = Category.builder()
                .name(request.getName())
                .type(request.getType())
                .owner(owner)
                .build();

        return toResponse(categoryRepository.save(category));
    }

    public List<CategoryResponse> listVisible(Authentication authentication) {
        User user = currentUserProvider.resolve(authentication);
        return categoryRepository.findVisibleToUser(user.getId())
                .stream().map(this::toResponse).toList();
    }

    public Category findEntityById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }

    private CategoryResponse toResponse(Category c) {
        return CategoryResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .type(c.getType())
                .global(c.getOwner() == null)
                .build();
    }
}
