package com.pmu.learning.interfaces;

import com.pmu.learning.dto.NoteRequest;
import com.pmu.learning.model.Note;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NoteInterface {
    List<Note> getAllNotes();

    Optional<Note> getNoteById(UUID id);

    Note createNote(NoteRequest request);

    Note updateNote(UUID id, NoteRequest request);

    void deleteNote(UUID id);
}
