package com.example.notes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Notebook {
    private final List<Note> notes = new ArrayList<>();

    public void addNote(Note note) {
        notes.add(Objects.requireNonNull(note, "note"));
    }

    public boolean removeNote(Note note) {
        return notes.remove(note);
    }

    public List<Note> getNotes() {
        return Collections.unmodifiableList(notes);
    }
}
