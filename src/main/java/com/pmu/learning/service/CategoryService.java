package com.pmu.learning.service;

import com.pmu.learning.interfaces.CategoryInterface;
import com.pmu.learning.model.Category;
import com.pmu.learning.model.User;
import com.pmu.learning.repository.CategoryRepository;
import com.pmu.learning.repository.NoteRepository;

import lombok.AllArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@AllArgsConstructor
public class CategoryService implements CategoryInterface {
    private final CategoryRepository repository;
    private final NoteRepository noteRepository;
    private final CurrentUserService currentUserService;

    @Override
    public List<Category> getAllCategories() {
        return repository.findAllByUser(currentUserService.getCurrentUser());
    }

    @Override
    public Optional<Category> getCategoryById(UUID id) {
        return repository.findByIdAndUser(id, currentUserService.getCurrentUser());
    }

    @Override
    public Category createCategory(Category category) {
        User user = currentUserService.getCurrentUser();

        return repository.existsByNameAndUser(category.getName(), user)
                ? repository.findByNameAndUser(category.getName(), user).get()
                : repository.save(Category.builder().name(category.getName()).user(user).build());
    }

    @Override
    public Category updateCategory(UUID id, Category updatedCategory) {
        Category existing = repository.findByIdAndUser(id, currentUserService.getCurrentUser()).orElseThrow(
                () -> new RuntimeException(
                        "Catégorie non trouvée pour l'utilisateur avec le nom : " + updatedCategory.getName()));

        existing.setName(updatedCategory.getName());
        return repository.save(existing);
    }

    @Override
    @Transactional
    public void deleteCategory(UUID id) {
        Category category = repository.findByIdAndUser(id, currentUserService.getCurrentUser())
                .orElseThrow(() -> new RuntimeException("Catégorie non trouvée pour l’utilisateur"));

        // Supprimer toutes les notes liées à cette catégorie
        noteRepository.deleteByCategoryId(category.getId());

        repository.delete(category);
    }
}
