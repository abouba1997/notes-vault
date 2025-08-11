package com.pmu.learning.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import com.pmu.learning.model.Category;
import com.pmu.learning.model.Note;
import com.pmu.learning.model.Priority;
import com.pmu.learning.model.User;

public interface NoteRepository extends JpaRepository<Note, UUID> {

    // Trouver toutes les notes de l'utilisateur
    List<Note> findAllByUser(User user);

    // Rechercher une note par utilisateur et ID
    Optional<Note> findByIdAndUser(UUID id, User user);

    // Rechercher par catégorie
    List<Note> findByCategoryAndUser(Category category, User user);

    // Rechercher par priorité et utilisateur
    List<Note> findByPriorityAndUser(Priority priority, User user);

    // Supprimer par catégorie
    @Transactional
    void deleteByCategoryId(UUID categoryId);

    // Rechercher par mot-clé dans le titre ou le contenu
    List<Note> findByUserAndTitleContainingIgnoreCaseOrContentContainingIgnoreCase(User user, String title,
            String content);
}
