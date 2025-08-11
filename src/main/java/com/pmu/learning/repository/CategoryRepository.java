package com.pmu.learning.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pmu.learning.model.Category;
import com.pmu.learning.model.User;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
    Optional<Category> findByNameAndUser(String name, User user);

    List<Category> findAllByUser(User user);

    Optional<Category> findByIdAndUser(UUID id, User user);

    boolean existsByNameAndUser(String name, User user);
}
