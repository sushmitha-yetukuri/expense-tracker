package com.expensetracker.repository;

import com.expensetracker.entity.Category;
import com.expensetracker.entity.CategoryType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    // Global (owner is null) categories plus the given user's custom ones
    @org.springframework.data.jpa.repository.Query(
            "SELECT c FROM Category c WHERE c.owner IS NULL OR c.owner.id = :userId")
    List<Category> findVisibleToUser(Long userId);

    @org.springframework.data.jpa.repository.Query(
            "SELECT c FROM Category c WHERE (c.owner IS NULL OR c.owner.id = :userId) AND c.type = :type")
    List<Category> findVisibleToUserByType(Long userId, CategoryType type);
}
