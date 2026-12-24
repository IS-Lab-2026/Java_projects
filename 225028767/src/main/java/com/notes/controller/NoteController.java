package com.notes.controller;

import com.notes.model.Note;
import com.notes.model.NoteDao;
import com.notes.model.User;
import com.notes.service.GeminiService;
import com.notes.view.MainFrame;

import javax.swing.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Controller coordinating the Note model, NoteDao database persistence, MainFrame view, and GeminiService.
 */
public class NoteController {

    private final User currentUser;
    private final NoteDao noteDao;
    private final MainFrame view;
    private final GeminiService geminiService;
    private final Runnable onLogout;

    private Note currentNote;
    private boolean updatingSelectionProgrammatically;

    public NoteController(
            User currentUser,
            NoteDao noteDao,
            MainFrame view,
            GeminiService geminiService,
            Runnable onLogout
    ) {
        this.currentUser = currentUser;
        this.noteDao = noteDao;
        this.view = view;
        this.geminiService = geminiService;
        this.onLogout = onLogout;
        this.currentNote = new Note(currentUser.getId(), "");

        this.view.setLoggedInUser(currentUser.getUsername());
        this.view.addSummarizeListener(e -> handleSummarizeAndSave());
        this.view.addClearListener(e -> handleClear());
        this.view.addNewNoteListener(e -> handleNewNote());
        this.view.addDeleteNoteListener(e -> handleDeleteSelected());
        this.view.addLogoutListener(e -> handleLogout());
        this.view.addNoteSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !updatingSelectionProgrammatically) {
                handleNoteSelected();
            }
        });

        loadSavedNotes();
    }

    private void loadSavedNotes() {
        try {
            List<Note> notes = noteDao.findByUserId(currentUser.getId());
            updatingSelectionProgrammatically = true;
            view.setNotesList(notes);
        } catch (SQLException e) {
            view.showError("Failed to load saved notes: " + e.getMessage());
        } finally {
            updatingSelectionProgrammatically = false;
        }
    }

    private void handleNoteSelected() {
        Note selected = view.getSelectedNote();
        if (selected == null) {
            return;
        }
        currentNote = selected;
        view.setNotesText(selected.getContent());
        view.setSummaryText(selected.getSummary());
    }

    private void handleNewNote() {
        currentNote = new Note(currentUser.getId(), "");
        updatingSelectionProgrammatically = true;
        try {
            view.clearFields();
        } finally {
            updatingSelectionProgrammatically = false;
        }
    }

    private void handleClear() {
        handleNewNote();
    }

    private void handleDeleteSelected() {
        Note selected = view.getSelectedNote();
        if (selected == null) {
            view.showWarning("Select a saved note from the list to delete.");
            return;
        }

        if (!view.confirmAction("Delete \"" + selected + "\"?", "Confirm Delete")) {
            return;
        }

        try {
            noteDao.deleteById(selected.getId(), currentUser.getId());
            if (currentNote != null && currentNote.getId() == selected.getId()) {
                handleNewNote();
            }
            loadSavedNotes();
        } catch (SQLException e) {
            view.showError("Failed to delete note: " + e.getMessage());
        }
    }

    private void handleSummarizeAndSave() {
        String text = view.getNotesText().trim();
        if (text.isEmpty()) {
            view.showWarning("Enter your notes!");
            return;
        }

        if (!geminiService.hasApiKey()) {
            view.showWarning(
                    "Please set your Google API key in GeminiService.java (API_KEY) "
                            + "or the GEMINI_API_KEY environment variable."
            );
            return;
        }

        currentNote.setUserId(currentUser.getId());
        currentNote.setTitle(Note.deriveTitle(text));
        currentNote.setContent(text);
        currentNote.setSummary("");
        view.setLoading(true);

        Note noteToProcess = currentNote;
        SwingWorker<Note, Void> worker = new SwingWorker<>() {
            @Override
            protected Note doInBackground() throws Exception {
                String generatedSummary = geminiService.summarize(noteToProcess.getContent());
                noteToProcess.setSummary(generatedSummary);
                return noteDao.save(noteToProcess);
            }

            @Override
            protected void done() {
                view.setLoading(false);
                try {
                    Note savedNote = get();
                    currentNote = savedNote;
                    view.setSummaryText(savedNote.getSummary());
                    loadSavedNotes();
                    updatingSelectionProgrammatically = true;
                    try {
                        view.selectNoteById(savedNote.getId());
                    } finally {
                        updatingSelectionProgrammatically = false;
                    }
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    view.setSummaryText("Error: " + cause.getMessage());
                }
            }
        };

        worker.execute();
    }

    private void handleLogout() {
        if (onLogout != null) {
            onLogout.run();
        }
    }
}
