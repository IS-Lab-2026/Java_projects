package com.mycompany.clubconnect;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {

    private static final Color HEADER_BG = new Color(242, 242, 242);
    private static final Color HEADER_BORDER = new Color(208, 208, 208);
    private static final Color TEXT_DARK = new Color(45, 45, 45);
    private static final Color ACCENT_GREY = new Color(68, 68, 68);
    private static final Color STATUS_ACTIVE_FG = new Color(50, 50, 50);
    private static final Color STATUS_INACTIVE_FG = new Color(130, 130, 130);
    private static final Color MUTED_TEXT = new Color(108, 108, 108);
    private static final Color SELECTION_BG = new Color(220, 220, 220);

    private final DataStore dataStore;
    private boolean suppressComboEvents;

    // Tab 1: Incoming Freshmen components
    private JTextField searchField;
    private JComboBox<String> categoryFilterCombo;
    private DefaultTableModel directoryTableModel;
    private JTable directoryTable;
    private List<Club> displayedActiveClubs = new ArrayList<>();
    private Club selectedFreshmanClub;

    private JLabel profileTitleLabel;
    private JLabel profileScheduleLabel;
    private JTextArea profileMissionArea;
    private JLabel formClubBannerLabel;
    private JTextField fullNameField;
    private JTextField whatsappField;
    private JTextField emailField;
    private JTextField programField;
    private JButton submitLeadButton;

    // Tab 2: Club Leaders components
    private JComboBox<Club> leaderClubCombo;
    private JPasswordField leaderPasswordField;
    private JButton unlockButton;
    private JButton lockButton;
    private JLabel leaderStatusLabel;
    private DefaultTableModel leadsTableModel;
    private JTable leadsTable;
    private JButton toggleOnboardedButton;
    private JButton refreshLeadsButton;
    private JButton exportCsvButton;
    private Club unlockedClub;
    private List<StudentLead> displayedClubLeads = new ArrayList<>();

    // Tab 3: Student Affairs components
    private JLabel totalClubsKpiLabel;
    private JLabel activeClubsKpiLabel;
    private JLabel totalLeadsKpiLabel;
    private JLabel onboardedLeadsKpiLabel;
    private DefaultTableModel oversightTableModel;
    private JTable oversightTable;
    private List<Club> displayedAllClubs = new ArrayList<>();
    private JButton toggleClubStatusButton;

    private JTextField newClubNameField;
    private JComboBox<String> newClubCategoryCombo;
    private JTextField newClubScheduleField;
    private JTextArea newClubMissionArea;
    private JTextField newClubPasswordField;
    private JCheckBox newClubActiveCheck;

    public MainFrame(DataStore dataStore) {
        this.dataStore = dataStore;
        initializeFrame();
        buildLayout();
        refreshAllViews();
    }

    private void initializeFrame() {
        setTitle("ClubConnect - University Club Directory & Student Onboarding");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 720);
        setMinimumSize(new Dimension(960, 640));
        setLocationRelativeTo(null);
    }

    private void buildLayout() {
        Container contentPane = getContentPane();
        contentPane.setLayout(new BorderLayout());

        contentPane.add(buildHeaderBanner(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(tabbedPane.getFont().deriveFont(Font.BOLD, 13f));
        tabbedPane.setBorder(new EmptyBorder(8, 10, 10, 10));

        tabbedPane.addTab("Incoming Freshmen (Directory & Sign-Up)", buildFreshmenTab());
        tabbedPane.addTab("Club Leaders (Admin & Export)", buildClubLeadersTab());
        tabbedPane.addTab("Student Affairs (Campus Oversight)", buildStudentAffairsTab());

        contentPane.add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel buildHeaderBanner() {
        JPanel banner = new JPanel(new BorderLayout(12, 4));
        banner.setBackground(HEADER_BG);
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, HEADER_BORDER),
                new EmptyBorder(14, 18, 14, 18)
        ));

        JPanel titleGroup = new JPanel(new GridLayout(2, 1, 0, 2));
        titleGroup.setOpaque(false);

        JLabel title = new JLabel("ClubConnect");
        title.setForeground(TEXT_DARK);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));

        JLabel subtitle = new JLabel("Centralized University Club Directory & Direct Student Onboarding");
        subtitle.setForeground(MUTED_TEXT);
        subtitle.setFont(subtitle.getFont().deriveFont(Font.PLAIN, 12f));

        titleGroup.add(title);
        titleGroup.add(subtitle);

        JLabel storageLabel = new JLabel("Database: " + dataStore.getDataDirectoryPath());
        storageLabel.setForeground(MUTED_TEXT);
        storageLabel.setFont(storageLabel.getFont().deriveFont(Font.PLAIN, 11f));
        storageLabel.setVerticalAlignment(SwingConstants.BOTTOM);

        banner.add(titleGroup, BorderLayout.WEST);
        banner.add(storageLabel, BorderLayout.EAST);
        return banner;
    }

    // =========================================================================
    // TAB 1: INCOMING FRESHMEN (DIRECTORY & SIGN-UP)
    // =========================================================================

    private JPanel buildFreshmenTab() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Left: Directory + Profile
        JPanel leftPanel = new JPanel(new BorderLayout(8, 8));

        JPanel filterPanel = new JPanel(new BorderLayout(8, 6));
        filterPanel.setBorder(new TitledBorder("Discover Active Campus Clubs"));

        JPanel filterControls = new JPanel(new GridBagLayout());
        filterControls.setBorder(new EmptyBorder(4, 6, 6, 6));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 4, 2, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        filterControls.add(new JLabel("Search:"), gbc);

        searchField = new JTextField();
        searchField.setToolTipText("Filter by club name, category, or mission keyword");
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        filterControls.add(searchField, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        filterControls.add(new JLabel("Category:"), gbc);

        categoryFilterCombo = new JComboBox<>();
        applyComboSelectionStyle(categoryFilterCombo);
        categoryFilterCombo.setPreferredSize(new Dimension(165, 26));
        gbc.gridx = 3;
        gbc.weightx = 0.35;
        filterControls.add(categoryFilterCombo, gbc);

        JButton clearFilterBtn = new JButton("Reset");
        gbc.gridx = 4;
        gbc.weightx = 0;
        filterControls.add(clearFilterBtn, gbc);

        filterPanel.add(filterControls, BorderLayout.CENTER);
        leftPanel.add(filterPanel, BorderLayout.NORTH);

        directoryTableModel = new DefaultTableModel(
                new Object[]{"Club Name", "Category", "Meeting Schedule"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        directoryTable = new JTable(directoryTableModel);
        directoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        applyTableSelectionStyle(directoryTable);
        directoryTable.setRowHeight(26);
        directoryTable.getTableHeader().setReorderingAllowed(false);
        directoryTable.getColumnModel().getColumn(0).setPreferredWidth(210);
        directoryTable.getColumnModel().getColumn(1).setPreferredWidth(115);
        directoryTable.getColumnModel().getColumn(2).setPreferredWidth(230);

        JScrollPane tableScroll = new JScrollPane(directoryTable);
        leftPanel.add(tableScroll, BorderLayout.CENTER);

        JPanel profileCard = new JPanel(new BorderLayout(6, 6));
        profileCard.setBorder(new TitledBorder("Selected Club Profile"));
        profileCard.setPreferredSize(new Dimension(0, 170));

        JPanel profileMeta = new JPanel(new GridLayout(2, 1, 2, 3));
        profileMeta.setBorder(new EmptyBorder(4, 8, 2, 8));

        profileTitleLabel = new JLabel("Select a club above to view its mission and schedule");
        profileTitleLabel.setFont(profileTitleLabel.getFont().deriveFont(Font.BOLD, 14f));
        profileTitleLabel.setForeground(TEXT_DARK);

        profileScheduleLabel = new JLabel("Meeting Schedule: -");
        profileScheduleLabel.setForeground(MUTED_TEXT);

        profileMeta.add(profileTitleLabel);
        profileMeta.add(profileScheduleLabel);

        profileMissionArea = new JTextArea(4, 30);
        profileMissionArea.setEditable(false);
        profileMissionArea.setLineWrap(true);
        profileMissionArea.setWrapStyleWord(true);
        profileMissionArea.setBackground(new Color(246, 246, 246));
        profileMissionArea.setBackground(new Color(246, 246, 246));
        profileMissionArea.setForeground(Color.BLACK);
        profileMissionArea.setBorder(new EmptyBorder(6, 8, 6, 8));
        profileMissionArea.setBorder(new EmptyBorder(6, 8, 6, 8));

        profileCard.add(profileMeta, BorderLayout.NORTH);
        profileCard.add(new JScrollPane(profileMissionArea), BorderLayout.CENTER);

        leftPanel.add(profileCard, BorderLayout.SOUTH);

        // Right: Registration Form
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(new TitledBorder("Freshman Interest & Onboarding Sign-Up"));

        JPanel formContainer = new JPanel(new GridBagLayout());
        formContainer.setBorder(new EmptyBorder(12, 14, 12, 14));
        GridBagConstraints fg = new GridBagConstraints();
        fg.insets = new Insets(5, 4, 5, 4);
        fg.fill = GridBagConstraints.HORIZONTAL;
        fg.weightx = 1.0;
        fg.gridx = 0;

        int row = 0;
        formClubBannerLabel = new JLabel("Selected Club: None");
        formClubBannerLabel.setFont(formClubBannerLabel.getFont().deriveFont(Font.BOLD, 13f));
        formClubBannerLabel.setForeground(ACCENT_GREY);
        fg.gridy = row++;
        formContainer.add(formClubBannerLabel, fg);

        JLabel privacyNote = new JLabel("Submit your verified details once per club for direct WhatsApp/email onboarding.");
        privacyNote.setFont(privacyNote.getFont().deriveFont(Font.PLAIN, 11f));
        privacyNote.setForeground(MUTED_TEXT);
        fg.gridy = row++;
        fg.insets = new Insets(0, 4, 12, 4);
        formContainer.add(privacyNote, fg);

        fg.insets = new Insets(6, 4, 2, 4);
        fg.gridy = row++;
        formContainer.add(createBoldLabel("Full Name *"), fg);

        fullNameField = new JTextField();
        fg.gridy = row++;
        fg.insets = new Insets(0, 4, 8, 4);
        formContainer.add(fullNameField, fg);

        fg.insets = new Insets(6, 4, 2, 4);
        fg.gridy = row++;
        formContainer.add(createBoldLabel("International WhatsApp Number *"), fg);

        whatsappField = new JTextField();
        fg.gridy = row++;
        fg.insets = new Insets(0, 4, 2, 4);
        formContainer.add(whatsappField, fg);

        JLabel whatsappHint = createHintLabel("Required format: + followed by 8-15 digits (e.g. +250788123456)");
        fg.gridy = row++;
        fg.insets = new Insets(0, 4, 8, 4);
        formContainer.add(whatsappHint, fg);

        fg.insets = new Insets(6, 4, 2, 4);
        fg.gridy = row++;
        formContainer.add(createBoldLabel("University Email *"), fg);

        emailField = new JTextField();
        fg.gridy = row++;
        fg.insets = new Insets(0, 4, 2, 4);
        formContainer.add(emailField, fg);

        JLabel emailHint = createHintLabel("Example: student@university.edu");
        fg.gridy = row++;
        fg.insets = new Insets(0, 4, 8, 4);
        formContainer.add(emailHint, fg);

        fg.insets = new Insets(6, 4, 2, 4);
        fg.gridy = row++;
        formContainer.add(createBoldLabel("Academic Program *"), fg);

        programField = new JTextField();
        fg.gridy = row++;
        fg.insets = new Insets(0, 4, 2, 4);
        formContainer.add(programField, fg);

        JLabel programHint = createHintLabel("Example: BSc Computer Science, Year 1");
        fg.gridy = row++;
        fg.insets = new Insets(0, 4, 14, 4);
        formContainer.add(programHint, fg);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton clearFormBtn = new JButton("Clear Form");
        submitLeadButton = new JButton("Submit Registration");
        submitLeadButton.setFont(submitLeadButton.getFont().deriveFont(Font.BOLD));
        btnPanel.add(clearFormBtn);
        btnPanel.add(submitLeadButton);

        fg.gridy = row++;
        fg.insets = new Insets(4, 4, 4, 4);
        formContainer.add(btnPanel, fg);

        fg.gridy = row;
        fg.weighty = 1.0;
        fg.fill = GridBagConstraints.BOTH;
        formContainer.add(Box.createVerticalGlue(), fg);

        rightPanel.add(formContainer, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setResizeWeight(0.58);
        splitPane.setDividerLocation(590);
        splitPane.setOneTouchExpandable(true);
        root.add(splitPane, BorderLayout.CENTER);

        // Listeners
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshFreshmenDirectoryTable();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshFreshmenDirectoryTable();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshFreshmenDirectoryTable();
            }
        });

        categoryFilterCombo.addActionListener(e -> {
            if (!suppressComboEvents) {
                refreshFreshmenDirectoryTable();
            }
        });

        clearFilterBtn.addActionListener(e -> {
            searchField.setText("");
            if (categoryFilterCombo.getItemCount() > 0) {
                categoryFilterCombo.setSelectedIndex(0);
            }
            refreshFreshmenDirectoryTable();
        });

        directoryTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateSelectedFreshmanClubFromTable();
            }
        });

        clearFormBtn.addActionListener(e -> clearFreshmanForm());
        submitLeadButton.addActionListener(e -> handleSubmitLead());

        return root;
    }

    private void refreshCategoryFilterCombo() {
        suppressComboEvents = true;
        try {
            String previousSelection = (String) categoryFilterCombo.getSelectedItem();
            categoryFilterCombo.removeAllItems();
            categoryFilterCombo.addItem("All Categories");
            for (String category : dataStore.getActiveCategories()) {
                categoryFilterCombo.addItem(category);
            }
            if (previousSelection != null) {
                categoryFilterCombo.setSelectedItem(previousSelection);
            }
            if (categoryFilterCombo.getSelectedIndex() < 0 && categoryFilterCombo.getItemCount() > 0) {
                categoryFilterCombo.setSelectedIndex(0);
            }
        } finally {
            suppressComboEvents = false;
        }
    }

    private void refreshFreshmenDirectoryTable() {
        String previouslySelectedId = selectedFreshmanClub != null ? selectedFreshmanClub.getId() : null;
        String query = searchField.getText();
        String category = (String) categoryFilterCombo.getSelectedItem();

        displayedActiveClubs = dataStore.searchActiveClubs(query, category);
        directoryTableModel.setRowCount(0);
        for (Club club : displayedActiveClubs) {
            directoryTableModel.addRow(new Object[]{
                    club.getName(),
                    club.getCategory(),
                    club.getMeetingSchedule()
            });
        }

        int rowToSelect = -1;
        if (previouslySelectedId != null) {
            for (int i = 0; i < displayedActiveClubs.size(); i++) {
                if (displayedActiveClubs.get(i).getId().equals(previouslySelectedId)) {
                    rowToSelect = i;
                    break;
                }
            }
        }
        if (rowToSelect < 0 && !displayedActiveClubs.isEmpty()) {
            rowToSelect = 0;
        }
        if (rowToSelect >= 0) {
            directoryTable.setRowSelectionInterval(rowToSelect, rowToSelect);
        } else {
            selectedFreshmanClub = null;
            updateFreshmanProfileCard(null);
        }
    }

    private void updateSelectedFreshmanClubFromTable() {
        int row = directoryTable.getSelectedRow();
        if (row >= 0 && row < displayedActiveClubs.size()) {
            selectedFreshmanClub = displayedActiveClubs.get(row);
        } else {
            selectedFreshmanClub = null;
        }
        updateFreshmanProfileCard(selectedFreshmanClub);
    }

    private void updateFreshmanProfileCard(Club club) {
        if (club == null) {
            profileTitleLabel.setText("No active club selected");
            profileScheduleLabel.setText("Meeting Schedule: -");
            profileMissionArea.setText("Select an active university club from the directory above to inspect its mission and meeting times.");
            formClubBannerLabel.setText("Selected Club: None");
            submitLeadButton.setEnabled(false);
        } else {
            profileTitleLabel.setText(club.getName() + "  [" + club.getCategory() + "]");
            profileScheduleLabel.setText("Meeting Schedule: " + club.getMeetingSchedule());
            profileMissionArea.setText(club.getMission());
            profileMissionArea.setCaretPosition(0);
            formClubBannerLabel.setText("Registering for: " + club.getName());
            submitLeadButton.setEnabled(true);
        }
    }

    private void clearFreshmanForm() {
        fullNameField.setText("");
        whatsappField.setText("");
        emailField.setText("");
        programField.setText("");
    }

    private void handleSubmitLead() {
        if (selectedFreshmanClub == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select an active club from the directory before submitting.",
                    "No Club Selected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            StudentLead created = dataStore.submitStudentLead(
                    selectedFreshmanClub,
                    fullNameField.getText(),
                    whatsappField.getText(),
                    emailField.getText(),
                    programField.getText()
            );

            clearFreshmanForm();
            refreshStudentAffairsKpis();
            refreshOversightTable();
            if (unlockedClub != null && unlockedClub.getId().equals(created.getClubId())) {
                refreshUnlockedLeadsTable();
            }

            JOptionPane.showMessageDialog(this,
                    "Registration confirmed!\n\n"
                            + "Student: " + created.getFullName() + "\n"
                            + "Club: " + created.getClubName() + "\n"
                            + "Reference ID: " + created.getId() + "\n\n"
                            + "Club leaders can now onboard you directly via WhatsApp or email.",
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to save registration to disk:\n" + ex.getMessage(),
                    "Storage Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================================
    // TAB 2: CLUB LEADERS (ADMIN & EXPORT)
    // =========================================================================

    private JPanel buildClubLeadersTab() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Top: Authentication Bar
        JPanel authPanel = new JPanel(new GridBagLayout());
        authPanel.setBorder(new TitledBorder("Club Leader Authentication"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        authPanel.add(new JLabel("Select Club:"), gbc);

        leaderClubCombo = new JComboBox<>();
        applyComboSelectionStyle(leaderClubCombo);
        leaderClubCombo.setPreferredSize(new Dimension(280, 26));
        gbc.gridx = 1;
        gbc.weightx = 0.45;
        authPanel.add(leaderClubCombo, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        authPanel.add(new JLabel("Password:"), gbc);

        leaderPasswordField = new JPasswordField(14);
        gbc.gridx = 3;
        gbc.weightx = 0.25;
        authPanel.add(leaderPasswordField, gbc);

        unlockButton = new JButton("Unlock Roster");
        unlockButton.setFont(unlockButton.getFont().deriveFont(Font.BOLD));
        gbc.gridx = 4;
        gbc.weightx = 0;
        authPanel.add(unlockButton, gbc);

        lockButton = new JButton("Lock");
        lockButton.setEnabled(false);
        gbc.gridx = 5;
        authPanel.add(lockButton, gbc);

        JLabel demoHint = new JLabel("(Demo password: admin123)");
        demoHint.setForeground(MUTED_TEXT);
        demoHint.setFont(demoHint.getFont().deriveFont(Font.PLAIN, 11f));
        gbc.gridx = 6;
        authPanel.add(demoHint, gbc);

        root.add(authPanel, BorderLayout.NORTH);

        // Center: Status & Leads Table
        JPanel centerPanel = new JPanel(new BorderLayout(6, 6));
        centerPanel.setBorder(new TitledBorder("Prospective Student Lead Roster"));

        leaderStatusLabel = new JLabel("Locked. Select your club and enter the leader password to view student contacts.");
        leaderStatusLabel.setBorder(new EmptyBorder(4, 6, 4, 6));
        leaderStatusLabel.setFont(leaderStatusLabel.getFont().deriveFont(Font.BOLD, 12f));
        leaderStatusLabel.setForeground(TEXT_DARK);
        centerPanel.add(leaderStatusLabel, BorderLayout.NORTH);

        leadsTableModel = new DefaultTableModel(
                new Object[]{"Lead ID", "Full Name", "WhatsApp Number", "University Email", "Academic Program", "Submitted At", "Onboarded"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        leadsTable = new JTable(leadsTableModel);
        leadsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        applyTableSelectionStyle(leadsTable);
        leadsTable.setRowHeight(26);
        leadsTable.getTableHeader().setReorderingAllowed(false);

        leadsTable.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (isSelected) {
    comp.setBackground(SELECTION_BG);
    comp.setForeground(Color.BLACK);
} else {
    comp.setBackground(table.getBackground());
    // keep the existing if/else for foreground color here
    if ("Yes".equals(value)) {
                        comp.setForeground(STATUS_ACTIVE_FG);
                    } else {
                        comp.setForeground(STATUS_INACTIVE_FG);
                    }
}
                
                setFont(getFont().deriveFont(Font.BOLD));
                return comp;
            }
        });

        centerPanel.add(new JScrollPane(leadsTable), BorderLayout.CENTER);
        root.add(centerPanel, BorderLayout.CENTER);

        // Bottom: Actions
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        refreshLeadsButton = new JButton("Refresh Roster");
        toggleOnboardedButton = new JButton("Toggle Onboarded Status");
        exportCsvButton = new JButton("Export Leads to CSV (Desktop)");
        exportCsvButton.setFont(exportCsvButton.getFont().deriveFont(Font.BOLD));

        refreshLeadsButton.setEnabled(false);
        toggleOnboardedButton.setEnabled(false);
        exportCsvButton.setEnabled(false);

        actionsPanel.add(refreshLeadsButton);
        actionsPanel.add(toggleOnboardedButton);
        actionsPanel.add(exportCsvButton);

        root.add(actionsPanel, BorderLayout.SOUTH);

        // Listeners
        unlockButton.addActionListener(e -> handleUnlockClub());
        leaderPasswordField.addActionListener(e -> handleUnlockClub());
        lockButton.addActionListener(e -> lockClubRoster());

        leaderClubCombo.addActionListener(e -> {
            if (!suppressComboEvents && unlockedClub != null) {
                Club currentComboClub = (Club) leaderClubCombo.getSelectedItem();
                if (currentComboClub == null || !currentComboClub.getId().equals(unlockedClub.getId())) {
                    lockClubRoster();
                }
            }
        });

        refreshLeadsButton.addActionListener(e -> refreshUnlockedLeadsTable());
        toggleOnboardedButton.addActionListener(e -> handleToggleLeadOnboarded());
        exportCsvButton.addActionListener(e -> handleExportCsv());

        leadsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && unlockedClub != null && leadsTable.getSelectedRow() >= 0) {
                    handleToggleLeadOnboarded();
                }
            }
        });

        return root;
    }

    private void refreshLeaderClubCombo() {
        suppressComboEvents = true;
        try {
            Club previous = (Club) leaderClubCombo.getSelectedItem();
            String prevId = previous != null ? previous.getId() : null;

            leaderClubCombo.removeAllItems();
            List<Club> allClubs = dataStore.getAllClubs();
            int idxToSelect = 0;
            for (int i = 0; i < allClubs.size(); i++) {
                Club club = allClubs.get(i);
                leaderClubCombo.addItem(club);
                if (prevId != null && club.getId().equals(prevId)) {
                    idxToSelect = i;
                }
            }
            if (leaderClubCombo.getItemCount() > 0) {
                leaderClubCombo.setSelectedIndex(idxToSelect);
            }
        } finally {
            suppressComboEvents = false;
        }
    }

    private void handleUnlockClub() {
        Club chosen = (Club) leaderClubCombo.getSelectedItem();
        if (chosen == null) {
            JOptionPane.showMessageDialog(this,
                    "No clubs are currently available.",
                    "No Club Selected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String enteredPassword = new String(leaderPasswordField.getPassword());
        if (!chosen.verifyPassword(enteredPassword)) {
            JOptionPane.showMessageDialog(this,
                    "Incorrect leader password for " + chosen.getName() + ".\nHint: Demo password is \"admin123\".",
                    "Authentication Failed",
                    JOptionPane.ERROR_MESSAGE);
            leaderPasswordField.selectAll();
            leaderPasswordField.requestFocusInWindow();
            return;
        }

        unlockedClub = chosen;
        leaderPasswordField.setText("");
        lockButton.setEnabled(true);
        refreshLeadsButton.setEnabled(true);
        toggleOnboardedButton.setEnabled(true);
        exportCsvButton.setEnabled(true);
        refreshUnlockedLeadsTable();
    }

    private void lockClubRoster() {
        unlockedClub = null;
        displayedClubLeads = new ArrayList<>();
        leadsTableModel.setRowCount(0);
        lockButton.setEnabled(false);
        refreshLeadsButton.setEnabled(false);
        toggleOnboardedButton.setEnabled(false);
        exportCsvButton.setEnabled(false);
        leaderStatusLabel.setText("Locked. Select your club and enter the leader password to view student contacts.");
    }

    private void refreshUnlockedLeadsTable() {
        if (unlockedClub == null) {
            return;
        }

        int previouslySelectedRow = leadsTable.getSelectedRow();
        displayedClubLeads = dataStore.getLeadsForClub(unlockedClub.getId());
        leadsTableModel.setRowCount(0);

        int onboardedCount = 0;
        for (StudentLead lead : displayedClubLeads) {
            if (lead.isOnboarded()) {
                onboardedCount++;
            }
            leadsTableModel.addRow(new Object[]{
                    lead.getId(),
                    lead.getFullName(),
                    lead.getWhatsappNumber(),
                    lead.getUniversityEmail(),
                    lead.getAcademicProgram(),
                    lead.getSubmittedAt(),
                    lead.isOnboarded() ? "Yes" : "Pending"
            });
        }

        int total = displayedClubLeads.size();
        int pending = total - onboardedCount;
        leaderStatusLabel.setText(String.format(
                "Unlocked: %s  |  Total Leads: %d  |  Onboarded: %d  |  Pending: %d",
                unlockedClub.getName(), total, onboardedCount, pending));

        if (previouslySelectedRow >= 0 && previouslySelectedRow < displayedClubLeads.size()) {
            leadsTable.setRowSelectionInterval(previouslySelectedRow, previouslySelectedRow);
        }
    }

    private void handleToggleLeadOnboarded() {
        if (unlockedClub == null) {
            return;
        }
        int row = leadsTable.getSelectedRow();
        if (row < 0 || row >= displayedClubLeads.size()) {
            JOptionPane.showMessageDialog(this,
                    "Please select a student lead row in the table first.",
                    "No Lead Selected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        StudentLead target = displayedClubLeads.get(row);
        try {
            dataStore.toggleLeadOnboarded(target.getId());
            refreshUnlockedLeadsTable();
            refreshStudentAffairsKpis();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Unable to save onboarded status:\n" + ex.getMessage(),
                    "Storage Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleExportCsv() {
        if (unlockedClub == null) {
            return;
        }
        try {
            File exported = dataStore.exportClubLeadsToCsv(unlockedClub);
            JOptionPane.showMessageDialog(this,
                    "Club lead list exported successfully!\n\nSaved to:\n" + exported.getAbsolutePath(),
                    "CSV Export Complete",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Nothing to Export",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to export CSV file:\n" + ex.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================================
    // TAB 3: STUDENT AFFAIRS (CAMPUS OVERSIGHT)
    // =========================================================================

    private JPanel buildStudentAffairsTab() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Top KPI Bar
        JPanel kpiPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        kpiPanel.setBorder(new EmptyBorder(0, 0, 4, 0));

        totalClubsKpiLabel = createKpiCard("Total Clubs", "0", kpiPanel);
        activeClubsKpiLabel = createKpiCard("Active Clubs", "0", kpiPanel);
        totalLeadsKpiLabel = createKpiCard("Total Student Leads", "0", kpiPanel);
        onboardedLeadsKpiLabel = createKpiCard("Onboarded Students", "0", kpiPanel);

        root.add(kpiPanel, BorderLayout.NORTH);

        // Left: Club Registry & Status Toggle
        JPanel leftPanel = new JPanel(new BorderLayout(8, 8));
        leftPanel.setBorder(new TitledBorder("Campus Club Registry (Active & Inactive)"));

        oversightTableModel = new DefaultTableModel(
                new Object[]{"ID", "Club Name", "Category", "Meeting Schedule", "Leads", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        oversightTable = new JTable(oversightTableModel);
        oversightTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        applyTableSelectionStyle(oversightTable);
        oversightTable.setRowHeight(26);
        oversightTable.getTableHeader().setReorderingAllowed(false);
        oversightTable.getColumnModel().getColumn(0).setPreferredWidth(65);
        oversightTable.getColumnModel().getColumn(1).setPreferredWidth(185);
        oversightTable.getColumnModel().getColumn(2).setPreferredWidth(105);
        oversightTable.getColumnModel().getColumn(3).setPreferredWidth(190);
        oversightTable.getColumnModel().getColumn(4).setPreferredWidth(55);
        oversightTable.getColumnModel().getColumn(5).setPreferredWidth(75);

        oversightTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (isSelected) {
    comp.setBackground(SELECTION_BG);
    comp.setForeground(Color.BLACK);
} else {
    comp.setBackground(table.getBackground());
    // keep the existing if/else for foreground color here
    if ("Active".equals(value)) {
                        comp.setForeground(STATUS_ACTIVE_FG);
                    } else {
                        comp.setForeground(STATUS_INACTIVE_FG);
                    }
}
                
                setFont(getFont().deriveFont(Font.BOLD));
                return comp;
            }
        });

        leftPanel.add(new JScrollPane(oversightTable), BorderLayout.CENTER);

        JPanel oversightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        toggleClubStatusButton = new JButton("Toggle Active / Inactive Status");
        toggleClubStatusButton.setFont(toggleClubStatusButton.getFont().deriveFont(Font.BOLD));
        oversightActions.add(toggleClubStatusButton);
        leftPanel.add(oversightActions, BorderLayout.SOUTH);

        // Right: Approve / Add New Club Form
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(new TitledBorder("Approve & Add New University Club"));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 12, 10, 12));
        GridBagConstraints fg = new GridBagConstraints();
        fg.insets = new Insets(4, 4, 4, 4);
        fg.fill = GridBagConstraints.HORIZONTAL;
        fg.weightx = 1.0;
        fg.gridx = 0;

        int row = 0;
        fg.gridy = row++;
        form.add(createBoldLabel("Club Name *"), fg);

        newClubNameField = new JTextField();
        fg.gridy = row++;
        form.add(newClubNameField, fg);

        fg.gridy = row++;
        form.add(createBoldLabel("Category *"), fg);

        newClubCategoryCombo = new JComboBox<>(new String[]{
                "Technology",
                "Debate",
                "Arts",
                "Sports",
                "Community Service",
                "Academic",
                "Media & Journalism",
                "Cultural"
        });
        newClubCategoryCombo.setEditable(true);
applyComboSelectionStyle(newClubCategoryCombo);

        fg.gridy = row++;
        form.add(newClubCategoryCombo, fg);

        fg.gridy = row++;
        form.add(createBoldLabel("Meeting Schedule *"), fg);

        newClubScheduleField = new JTextField();
        fg.gridy = row++;
        form.add(newClubScheduleField, fg);

        fg.gridy = row++;
        form.add(createBoldLabel("Mission Summary *"), fg);

        newClubMissionArea = new JTextArea(4, 24);
        newClubMissionArea.setLineWrap(true);
        newClubMissionArea.setWrapStyleWord(true);
        fg.gridy = row++;
        fg.weighty = 0.5;
        fg.fill = GridBagConstraints.BOTH;
        form.add(new JScrollPane(newClubMissionArea), fg);

        fg.weighty = 0;
        fg.fill = GridBagConstraints.HORIZONTAL;
        fg.gridy = row++;
        form.add(createBoldLabel("Club Leader Password"), fg);

        newClubPasswordField = new JTextField("admin123");
        fg.gridy = row++;
        form.add(newClubPasswordField, fg);

        newClubActiveCheck = new JCheckBox("Active immediately in Freshmen Directory", true);
        fg.gridy = row++;
        form.add(newClubActiveCheck, fg);

        JPanel createBtnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton clearClubBtn = new JButton("Clear");
        JButton addClubBtn = new JButton("Approve & Add Club");
        addClubBtn.setFont(addClubBtn.getFont().deriveFont(Font.BOLD));
        createBtnBar.add(clearClubBtn);
        createBtnBar.add(addClubBtn);

        fg.gridy = row++;
        form.add(createBtnBar, fg);

        fg.gridy = row;
        fg.weighty = 0.5;
        form.add(Box.createVerticalGlue(), fg);

        rightPanel.add(form, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setResizeWeight(0.60);
        splitPane.setDividerLocation(610);
        splitPane.setOneTouchExpandable(true);
        root.add(splitPane, BorderLayout.CENTER);

        // Listeners
        toggleClubStatusButton.addActionListener(e -> handleToggleClubStatus());
        clearClubBtn.addActionListener(e -> clearNewClubForm());
        addClubBtn.addActionListener(e -> handleAddClub());

        return root;
    }

    private JLabel createKpiCard(String caption, String initialValue, JPanel container) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HEADER_BORDER),
                new EmptyBorder(8, 12, 8, 12)
        ));
        card.setBackground(new Color(250, 250, 250));

        JLabel captionLabel = new JLabel(caption);
        captionLabel.setForeground(MUTED_TEXT);
        captionLabel.setFont(captionLabel.getFont().deriveFont(Font.PLAIN, 11f));

        JLabel valueLabel = new JLabel(initialValue);
        valueLabel.setForeground(TEXT_DARK);
        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 20f));

        card.add(captionLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        container.add(card);
        return valueLabel;
    }

    private void refreshStudentAffairsKpis() {
        List<Club> all = dataStore.getAllClubs();
        int activeCount = dataStore.getActiveClubs().size();
        totalClubsKpiLabel.setText(String.valueOf(all.size()));
        activeClubsKpiLabel.setText(String.valueOf(activeCount));
        totalLeadsKpiLabel.setText(String.valueOf(dataStore.getTotalLeadCount()));
        onboardedLeadsKpiLabel.setText(String.valueOf(dataStore.getTotalOnboardedCount()));
    }

    private void refreshOversightTable() {
        int selectedRow = oversightTable.getSelectedRow();
        String selectedClubId = (selectedRow >= 0 && selectedRow < displayedAllClubs.size())
                ? displayedAllClubs.get(selectedRow).getId()
                : null;

        displayedAllClubs = dataStore.getAllClubs();
        oversightTableModel.setRowCount(0);
        int rowToRestore = -1;

        for (int i = 0; i < displayedAllClubs.size(); i++) {
            Club club = displayedAllClubs.get(i);
            oversightTableModel.addRow(new Object[]{
                    club.getId(),
                    club.getName(),
                    club.getCategory(),
                    club.getMeetingSchedule(),
                    dataStore.getLeadCountForClub(club.getId()),
                    club.isActive() ? "Active" : "Inactive"
            });
            if (selectedClubId != null && club.getId().equals(selectedClubId)) {
                rowToRestore = i;
            }
        }

        if (rowToRestore >= 0) {
            oversightTable.setRowSelectionInterval(rowToRestore, rowToRestore);
        }
    }

    private void handleToggleClubStatus() {
        int row = oversightTable.getSelectedRow();
        if (row < 0 || row >= displayedAllClubs.size()) {
            JOptionPane.showMessageDialog(this,
                    "Please select a club in the registry table first.",
                    "No Club Selected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Club selected = displayedAllClubs.get(row);
        try {
            Club updated = dataStore.toggleClubStatus(selected.getId());
            refreshAllViews();
            JOptionPane.showMessageDialog(this,
                    updated.getName() + " is now " + (updated.isActive() ? "Active" : "Inactive") + ".",
                    "Club Status Updated",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to update club status:\n" + ex.getMessage(),
                    "Storage Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearNewClubForm() {
        newClubNameField.setText("");
        if (newClubCategoryCombo.getItemCount() > 0) {
            newClubCategoryCombo.setSelectedIndex(0);
        }
        newClubScheduleField.setText("");
        newClubMissionArea.setText("");
        newClubPasswordField.setText("admin123");
        newClubActiveCheck.setSelected(true);
    }

    private void handleAddClub() {
        Object categoryItem = newClubCategoryCombo.getEditor().getItem();
        String categoryText = categoryItem == null ? "" : categoryItem.toString();

        try {
            Club created = dataStore.addClub(
                    newClubNameField.getText(),
                    categoryText,
                    newClubMissionArea.getText(),
                    newClubScheduleField.getText(),
                    newClubPasswordField.getText(),
                    newClubActiveCheck.isSelected()
            );

            clearNewClubForm();
            refreshAllViews();

            JOptionPane.showMessageDialog(this,
                    "Club approved and added successfully!\n\n"
                            + "ID: " + created.getId() + "\n"
                            + "Name: " + created.getName() + "\n"
                            + "Status: " + (created.isActive() ? "Active" : "Inactive"),
                    "Club Added",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to save new club:\n" + ex.getMessage(),
                    "Storage Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================================
    // SHARED HELPERS
    // =========================================================================

    private void refreshAllViews() {
        refreshCategoryFilterCombo();
        refreshFreshmenDirectoryTable();
        refreshLeaderClubCombo();
        if (unlockedClub != null) {
            refreshUnlockedLeadsTable();
        }
        refreshStudentAffairsKpis();
        refreshOversightTable();
    }

    private JLabel createBoldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 12f));
        return label;
    }

    private JLabel createHintLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.PLAIN, 11f));
        label.setForeground(MUTED_TEXT);
        return label;
    }
        private void applyTableSelectionStyle(JTable table) {
    table.setSelectionBackground(SELECTION_BG);
    table.setSelectionForeground(Color.BLACK);
    table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component comp = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
            if (isSelected) {
                comp.setBackground(SELECTION_BG);
                comp.setForeground(Color.BLACK);
            } else {
                comp.setBackground(Color.WHITE);
                comp.setForeground(TEXT_DARK);
            }
            return comp;
        }
    });
}

private void applyComboSelectionStyle(JComboBox<?> combo) {
    combo.setRenderer(new DefaultListCellRenderer() {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            Component comp = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (comp instanceof JComponent) {
                ((JComponent) comp).setOpaque(true);
            }
            if (isSelected) {
                comp.setBackground(SELECTION_BG);
                comp.setForeground(Color.BLACK);
            } else {
                comp.setBackground(Color.WHITE);
                comp.setForeground(Color.BLACK);
            }
            return comp;
        }
    });
}
        
        
}