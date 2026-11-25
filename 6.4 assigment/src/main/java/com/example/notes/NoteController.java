package com.example.notes;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class NoteController {
    @FXML
    private TextField titleField;
    @FXML
    private TextArea contentArea;
    @FXML
    private ListView<Note> notesList;
    @FXML
    private Button editButton;
    @FXML
    private Button deleteButton;
    @FXML
    private Label statusLabel;

    private final Notebook notebook = new Notebook();

    @FXML
    private void initialize() {
        notesList.getItems().setAll(notebook.getNotes());
        notesList.getSelectionModel().selectedItemProperty().addListener((observable, oldNote, selectedNote) -> {
            if (selectedNote != null) {
                titleField.setText(selectedNote.getTitle());
                contentArea.setText(selectedNote.getContent());
                statusLabel.setText("Editing selected note.");
            }
        });
        editButton.disableProperty().bind(notesList.getSelectionModel().selectedItemProperty().isNull());
        deleteButton.disableProperty().bind(notesList.getSelectionModel().selectedItemProperty().isNull());
    }

    @FXML
    private void handleAdd() {
        String title = titleField.getText().trim();
        String content = contentArea.getText().trim();
        if (!validate(title, content)) {
            return;
        }

        Note note = new Note(title, content);
        notebook.addNote(note);
        notesList.getItems().setAll(notebook.getNotes());
        notesList.getSelectionModel().select(note);
        statusLabel.setText("Note added.");
    }

    @FXML
    private void handleEdit() {
        Note selectedNote = notesList.getSelectionModel().getSelectedItem();
        if (selectedNote == null) {
            statusLabel.setText("Select a note to edit.");
            return;
        }

        String title = titleField.getText().trim();
        String content = contentArea.getText().trim();
        if (!validate(title, content)) {
            return;
        }

        selectedNote.setTitle(title);
        selectedNote.setContent(content);
        notesList.refresh();
        statusLabel.setText("Note updated.");
    }

    @FXML
    private void handleDelete() {
        Note selectedNote = notesList.getSelectionModel().getSelectedItem();
        if (selectedNote == null) {
            statusLabel.setText("Select a note to delete.");
            return;
        }

        notebook.removeNote(selectedNote);
        notesList.getItems().setAll(notebook.getNotes());
        clearEditor();
        statusLabel.setText("Note deleted.");
    }

    private boolean validate(String title, String content) {
        if (title.isBlank()) {
            statusLabel.setText("Enter a title for the note.");
            titleField.requestFocus();
            return false;
        }
        if (content.isBlank()) {
            statusLabel.setText("Enter some note content.");
            contentArea.requestFocus();
            return false;
        }
        return true;
    }

    private void clearEditor() {
        notesList.getSelectionModel().clearSelection();
        titleField.clear();
        contentArea.clear();
    }
}
