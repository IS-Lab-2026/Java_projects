package com.librarytracker.view;

import com.librarytracker.model.Book;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;

public final class LibraryTrackerView {
    private static final String HOME_CARD = "home";
    private static final String BORROW_CARD = "borrow";
    private static final String LOG_CARD = "log";
    private final JFrame frame = new JFrame("My Library");
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final JComboBox<Book> bookSelector = new JComboBox<>();
    private final JTextField studentName = new JTextField(24);
    private final JTextArea statusLog = new JTextArea();
    private Runnable borrowHandler = () -> { };
    private Runnable returnHandler = () -> { };
    private Runnable refreshHandler = () -> { };

    public LibraryTrackerView() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(760, 560));
        frame.setSize(900, 650);
        frame.setLocationRelativeTo(null);
        cards.add(createHomePanel(), HOME_CARD);
        cards.add(createBorrowPanel(), BORROW_CARD);
        cards.add(createLogPanel(), LOG_CARD);
        frame.setContentPane(cards);
    }

    public void setBorrowHandler(Runnable handler) {
        borrowHandler = handler;
    }

    public void setReturnHandler(Runnable handler) {
        returnHandler = handler;
    }

    public void setRefreshHandler(Runnable handler) {
        refreshHandler = handler;
    }

    public String getSelectedBookId() {
        Book selected = (Book) bookSelector.getSelectedItem();
        return selected == null ? null : selected.getBookId();
    }

    public String getStudentName() {
        return studentName.getText();
    }

    public void setBooks(List<Book> books) {
        String selectedId = getSelectedBookId();
        bookSelector.removeAllItems();
        for (Book book : books) {
            bookSelector.addItem(book);
            if (book.getBookId().equals(selectedId)) {
                bookSelector.setSelectedItem(book);
            }
        }
    }

    public void setStatusLog(String content) {
        statusLog.setText(content);
        statusLog.setCaretPosition(0);
    }

    public void showWindow() {
        frame.setVisible(true);
    }

    public void showInformation(String message) {
        JOptionPane.showMessageDialog(frame, message, "All done", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showWarning(String message) {
        JOptionPane.showMessageDialog(frame, message, "One quick thing", JOptionPane.WARNING_MESSAGE);
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(frame, message, "Something went wrong", JOptionPane.ERROR_MESSAGE);
    }

    private JPanel createHomePanel() {
        JPanel page = pagePanel();
        page.add(brandLabel(), BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(new EmptyBorder(70, 90, 50, 90));

        JLabel title = new JLabel("Welcome to your library");
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setAlignmentX(Box.LEFT_ALIGNMENT);
        JLabel subtitle = new JLabel("<html>Borrow a book, record a return, and see who's got what.</html>");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 16));
        subtitle.setAlignmentX(Box.LEFT_ALIGNMENT);
        center.add(title);
        center.add(Box.createVerticalStrut(12));
        center.add(subtitle);
        center.add(Box.createVerticalStrut(36));

        JButton manageButton = primaryButton("Borrow or return a book");
        manageButton.setAlignmentX(Box.LEFT_ALIGNMENT);
        manageButton.addActionListener(event -> cardLayout.show(cards, BORROW_CARD));
        JButton logButton = secondaryButton("Check books & loan history");
        logButton.setAlignmentX(Box.LEFT_ALIGNMENT);
        logButton.addActionListener(event -> {
            refreshHandler.run();
            cardLayout.show(cards, LOG_CARD);
        });
        JButton exitButton = textButton("Close");
        exitButton.setAlignmentX(Box.LEFT_ALIGNMENT);
        exitButton.addActionListener(event -> frame.dispose());
        center.add(manageButton);
        center.add(Box.createVerticalStrut(12));
        center.add(logButton);
        center.add(Box.createVerticalStrut(12));
        center.add(exitButton);
        page.add(center, BorderLayout.CENTER);
        page.add(footerLabel(), BorderLayout.SOUTH);
        return page;
    }

    private JPanel createBorrowPanel() {
        JPanel page = pagePanel();
        page.add(pageHeader("Borrow or return", "Choose a book and add the person's name."), BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(44, 80, 40, 80));

        JLabel bookLabel = fieldLabel("Book");
        bookLabel.setAlignmentX(Box.LEFT_ALIGNMENT);
        bookSelector.setFont(new Font("SansSerif", Font.PLAIN, 15));
        bookSelector.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        bookSelector.setAlignmentX(Box.LEFT_ALIGNMENT);
        JLabel studentLabel = fieldLabel("Name");
        studentLabel.setAlignmentX(Box.LEFT_ALIGNMENT);
        studentName.setFont(new Font("SansSerif", Font.PLAIN, 15));
        studentName.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        studentName.setAlignmentX(Box.LEFT_ALIGNMENT);

        form.add(bookLabel);
        form.add(Box.createVerticalStrut(8));
        form.add(bookSelector);
        form.add(Box.createVerticalStrut(24));
        form.add(studentLabel);
        form.add(Box.createVerticalStrut(8));
        form.add(studentName);
        form.add(Box.createVerticalStrut(28));

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));
        actions.setAlignmentX(Box.LEFT_ALIGNMENT);
        JButton borrowButton = primaryButton("Borrow");
        borrowButton.setAlignmentX(Box.LEFT_ALIGNMENT);
        borrowButton.addActionListener(event -> borrowHandler.run());
        JButton returnButton = secondaryButton("Return");
        returnButton.setAlignmentX(Box.LEFT_ALIGNMENT);
        returnButton.addActionListener(event -> returnHandler.run());
        JButton cancelButton = textButton("Back");
        cancelButton.setAlignmentX(Box.LEFT_ALIGNMENT);
        cancelButton.addActionListener(event -> cardLayout.show(cards, HOME_CARD));
        actions.add(borrowButton);
        actions.add(Box.createVerticalStrut(10));
        actions.add(returnButton);
        actions.add(Box.createVerticalStrut(8));
        actions.add(cancelButton);
        form.add(actions);
        page.add(form, BorderLayout.CENTER);
        return page;
    }

    private JPanel createLogPanel() {
        JPanel page = pagePanel();
        page.add(pageHeader("Books & loan history", "See what's available and what's been borrowed."), BorderLayout.NORTH);
        statusLog.setEditable(false);
        statusLog.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        statusLog.setBorder(new EmptyBorder(18, 18, 18, 18));
        JScrollPane scrollPane = new JScrollPane(statusLog);
        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(24, 36, 24, 36));
        content.add(scrollPane, BorderLayout.CENTER);
        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        JButton backButton = textButton("Back");
        backButton.addActionListener(event -> cardLayout.show(cards, HOME_CARD));
        JButton refreshButton = secondaryButton("Update");
        refreshButton.addActionListener(event -> refreshHandler.run());
        buttons.add(backButton);
        buttons.add(refreshButton);
        content.add(buttons, BorderLayout.SOUTH);
        page.add(content, BorderLayout.CENTER);
        return page;
    }

    private JPanel pagePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(28, 36, 24, 36));
        return panel;
    }

    private JLabel brandLabel() {
        JLabel label = new JLabel("  MY LIBRARY");
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        return label;
    }

    private JLabel pageHeader(String title, String subtitle) {
        JLabel label = new JLabel("<html><div style='padding:8px 0'>" +
                "<span style='font-size:24pt;font-weight:bold'>" + title + "</span><br>" +
                "<span style='font-size:11pt'>" + subtitle + "</span></div></html>");
        label.setBorder(new EmptyBorder(10, 0, 18, 0));
        return label;
    }

    private JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        return label;
    }

    private JLabel footerLabel() {
        JLabel label = new JLabel("Changes are saved automatically.", SwingConstants.LEFT);
        label.setBorder(new EmptyBorder(12, 0, 0, 0));
        return label;
    }

    private JButton primaryButton(String text) {
        return styledButton(text);
    }

    private JButton secondaryButton(String text) {
        return styledButton(text);
    }

    private JButton textButton(String text) {
        return styledButton(text);
    }

    private JButton styledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(12, 18, 12, 18));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(330, 48));
        button.setPreferredSize(new Dimension(330, 48));
        return button;
    }
}
