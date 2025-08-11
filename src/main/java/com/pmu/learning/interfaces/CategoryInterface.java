package com.pmu.learning.interfaces;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.pmu.learning.model.Category;

public interface CategoryInterface {
    List<Category> getAllCategories();

    Optional<Category> getCategoryById(UUID id);

    Category createCategory(Category Category);

    Category updateCategory(UUID id, Category updatedCategory);

    void deleteCategory(UUID id);
}
