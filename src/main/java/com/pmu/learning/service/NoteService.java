package com.pmu.learning.service;

import com.pmu.learning.dto.NoteRequest;
import com.pmu.learning.interfaces.NoteInterface;
import com.pmu.learning.model.Category;
import com.pmu.learning.model.Note;
import com.pmu.learning.model.User;
import com.pmu.learning.repository.CategoryRepository;
import com.pmu.learning.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NoteService implements NoteInterface {

    private final NoteRepository noteRepository;
    private final CategoryRepository categoryRepository;
    private final CurrentUserService currentUserService;

    @Override
    public List<Note> getAllNotes() {
        return noteRepository.findAllByUser(currentUserService.getCurrentUser());
    }

    @Override
    public Optional<Note> getNoteById(UUID id) {
        return noteRepository.findByIdAndUser(id, currentUserService.getCurrentUser());
    }

    @Override
    public Note createNote(NoteRequest request) {
        User user = currentUserService.getCurrentUser();
        Category category = categoryRepository.findByIdAndUser(request.getCategory(), user)
                .orElseThrow(() -> new RuntimeException("Catégorie introuvable"));

        Note note = Note.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .category(category)
                .priority(request.getPriority())
                .tags(request.getTags())
                .createdAt(LocalDate.now())
                .updatedAt(LocalDate.now())
                .user(user)
                .build();

        return noteRepository.save(note);
    }

    @Override
    public Note updateNote(UUID id, NoteRequest request) {
        User user = currentUserService.getCurrentUser();

        Note existing = noteRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("Note non trouvée"));

        Category category = categoryRepository.findByIdAndUser(request.getCategory(), user)
                .orElseThrow(() -> new RuntimeException("Catégorie non trouvée avec l’id : " + request.getCategory()));

        existing.setTitle(request.getTitle());
        existing.setContent(request.getContent());
        existing.setCategory(category);
        existing.setPriority(request.getPriority());
        existing.setTags(request.getTags());
        existing.setUpdatedAt(LocalDate.now());

        return noteRepository.save(existing);
    }

    @Override
    public void deleteNote(UUID id) {
        Note note = noteRepository.findByIdAndUser(id, currentUserService.getCurrentUser())
                .orElseThrow(() -> new RuntimeException("Note non trouvée"));

        noteRepository.delete(note);
    }
}
