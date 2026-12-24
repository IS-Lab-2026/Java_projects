package com.notes.view;

import com.notes.model.Note;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Swing View responsible for displaying the note editor, saved notes list, and summary.
 */
public class MainFrame extends JFrame {

    private final JLabel userLabel;
    private final DefaultListModel<Note> notesListModel;
    private final JList<Note> notesList;
    private final JTextArea notesArea;
    private final JTextArea summaryArea;
    private final JButton newNoteButton;
    private final JButton deleteNoteButton;
    private final JButton summarizeButton;
    private final JButton clearButton;
    private final JButton logoutButton;

    public MainFrame() {
        setTitle("AI Note Summarizer");
        setSize(980, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Top bar: current user + New Note + Logout
        userLabel = new JLabel("Signed in");
        userLabel.setFont(userLabel.getFont().deriveFont(Font.BOLD));
        newNoteButton = new JButton("New Note");
        logoutButton = new JButton("Logout");

        JPanel topActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        topActions.add(newNoteButton);
        topActions.add(logoutButton);

        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setBorder(new EmptyBorder(10, 12, 6, 12));
        topBar.add(userLabel, BorderLayout.WEST);
        topBar.add(topActions, BorderLayout.EAST);

        // Left sidebar: Saved Notes list + Delete button
        notesListModel = new DefaultListModel<>();
        notesList = new JList<>(notesListModel);
        notesList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane listScrollPane = new JScrollPane(notesList);
        listScrollPane.setBorder(BorderFactory.createTitledBorder("Saved Notes"));

        deleteNoteButton = new JButton("Delete Selected");
        JPanel sidebarPanel = new JPanel(new BorderLayout(0, 6));
        sidebarPanel.setPreferredSize(new Dimension(230, 0));
        sidebarPanel.add(listScrollPane, BorderLayout.CENTER);
        sidebarPanel.add(deleteNoteButton, BorderLayout.SOUTH);

        // Center-right: Your Notes & AI Summary
        notesArea = new JTextArea();
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);

        summaryArea = new JTextArea();
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        summaryArea.setEditable(false);

        JScrollPane notesScrollPane = new JScrollPane(notesArea);
        notesScrollPane.setBorder(BorderFactory.createTitledBorder("Your Notes"));

        JScrollPane summaryScrollPane = new JScrollPane(summaryArea);
        summaryScrollPane.setBorder(BorderFactory.createTitledBorder("AI Summary"));

        JPanel editorPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        editorPanel.add(notesScrollPane);
        editorPanel.add(summaryScrollPane);

        JPanel mainCenter = new JPanel(new BorderLayout(10, 10));
        mainCenter.setBorder(new EmptyBorder(4, 12, 8, 12));
        mainCenter.add(sidebarPanel, BorderLayout.WEST);
        mainCenter.add(editorPanel, BorderLayout.CENTER);

        // Bottom bar: Summarize & Save + Clear
        summarizeButton = new JButton("Summarize & Save");
        clearButton = new JButton("Clear");

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        bottomBar.add(summarizeButton);
        bottomBar.add(clearButton);

        add(topBar, BorderLayout.NORTH);
        add(mainCenter, BorderLayout.CENTER);
        add(bottomBar, BorderLayout.SOUTH);
    }

    public void setLoggedInUser(String username) {
        userLabel.setText("Signed in as: " + username);
    }

    public void setNotesList(List<Note> notes) {
        notesListModel.clear();
        for (Note note : notes) {
            notesListModel.addElement(note);
        }
    }

    public Note getSelectedNote() {
        return notesList.getSelectedValue();
    }

    public void selectNoteById(long noteId) {
        for (int i = 0; i < notesListModel.size(); i++) {
            if (notesListModel.getElementAt(i).getId() == noteId) {
                notesList.setSelectedIndex(i);
                return;
            }
        }
    }

    public void clearNoteSelection() {
        notesList.clearSelection();
    }

    public String getNotesText() {
        return notesArea.getText();
    }

    public void setNotesText(String text) {
        notesArea.setText(text != null ? text : "");
    }

    public void setSummaryText(String text) {
        summaryArea.setText(text != null ? text : "");
    }

    public void clearFields() {
        notesList.clearSelection();
        notesArea.setText("");
        summaryArea.setText("");
        notesArea.requestFocusInWindow();
    }

    public void setLoading(boolean loading) {
        summarizeButton.setEnabled(!loading);
        clearButton.setEnabled(!loading);
        newNoteButton.setEnabled(!loading);
        deleteNoteButton.setEnabled(!loading);
        logoutButton.setEnabled(!loading);
        notesList.setEnabled(!loading);
        if (loading) {
            summaryArea.setText("Generating summary...");
        }
    }

    public void addSummarizeListener(ActionListener listener) {
        summarizeButton.addActionListener(listener);
    }

    public void addClearListener(ActionListener listener) {
        clearButton.addActionListener(listener);
    }

    public void addNewNoteListener(ActionListener listener) {
        newNoteButton.addActionListener(listener);
    }

    public void addDeleteNoteListener(ActionListener listener) {
        deleteNoteButton.addActionListener(listener);
    }

    public void addLogoutListener(ActionListener listener) {
        logoutButton.addActionListener(listener);
    }

    public void addNoteSelectionListener(ListSelectionListener listener) {
        notesList.addListSelectionListener(listener);
    }

    public void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Notice", JOptionPane.WARNING_MESSAGE);
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public boolean confirmAction(String message, String title) {
        return JOptionPane.showConfirmDialog(
                this,
                message,
                title,
                JOptionPane.YES_NO_OPTION
        ) == JOptionPane.YES_OPTION;
    }
}
