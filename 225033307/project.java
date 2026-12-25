import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class UrClubsSwingApp extends JFrame {

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ==================== DOMAIN MODEL ====================

    enum Campus {
        NYARUGENGE_CST("Nyarugenge (CST)"),
        HUYE_CASS_CBE("Huye (CASS/CBE)"),
        REMERA_CMHS("Remera (CMHS)"),
        GIKONDO_CBE("Gikondo (CBE)"),
        BUSOGO_CAFF("Busogo (CAFF)"),
        NYAGATARE_CVAS("Nyagatare (CVAS)"),
        RUKARA_CE("Rukara (CE)");

        private final String label;

        Campus(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    enum MembershipStatus {
        ACTIVE,
        LEFT
    }

    static class Student {
        final String studentId;
        final String fullName;
        final String email;
        final Campus campus;
        final int yearOfStudy;

        Student(String studentId, String fullName, String email, Campus campus, int yearOfStudy) {
            this.studentId = studentId.trim();
            this.fullName = fullName.trim();
            this.email = email.trim();
            this.campus = Objects.requireNonNull(campus);
            this.yearOfStudy = yearOfStudy;
        }

        @Override
        public String toString() {
            return studentId + " - " + fullName + " (" + campus + ", Y" + yearOfStudy + ")";
        }
    }

    static class Club {
        final String clubId;
        final String name;
        final String category;
        final Campus homeCampus;
        final boolean crossCampusAllowed;
        final int maxMembers;
        final String description;

        Club(String clubId, String name, String category, Campus homeCampus,
             boolean crossCampusAllowed, int maxMembers, String description) {
            if (maxMembers <= 0) {
                throw new IllegalArgumentException("maxMembers must be greater than zero.");
            }
            this.clubId = clubId.trim();
            this.name = name.trim();
            this.category = category.trim();
            this.homeCampus = Objects.requireNonNull(homeCampus);
            this.crossCampusAllowed = crossCampusAllowed;
            this.maxMembers = maxMembers;
            this.description = description.trim();
        }

        @Override
        public String toString() {
            return clubId + " - " + name + " [" + homeCampus + "]";
        }
    }

    static class Membership {
        final String studentId;
        final String clubId;
        MembershipStatus status;
        final LocalDateTime joinedAt;
        LocalDateTime updatedAt;

        Membership(String studentId, String clubId, MembershipStatus status, LocalDateTime now) {
            this.studentId = studentId;
            this.clubId = clubId;
            this.status = status;
            this.joinedAt = now;
            this.updatedAt = now;
        }

        void reactivate(LocalDateTime now) {
            this.status = MembershipStatus.ACTIVE;
            this.updatedAt = now;
        }

        void leave(LocalDateTime now) {
            this.status = MembershipStatus.LEFT;
            this.updatedAt = now;
        }
    }

    // ==================== PLATFORM DATA & RULES ENGINE ====================

    static class ClubPlatformEngine {
        private final Map<String, Student> students = new LinkedHashMap<>();
        private final Map<String, Club> clubs = new LinkedHashMap<>();
        // Key: studentId + "::" + clubId
        private final Map<String, Membership> memberships = new LinkedHashMap<>();

        private String key(String studentId, String clubId) {
            return studentId.trim() + "::" + clubId.trim();
        }

        String registerStudent(String studentId, String fullName, String email, Campus campus, int yearOfStudy) {
            if (studentId == null || studentId.isBlank()) {
                return "Error: Student ID is required.";
            }
            String id = studentId.trim();
            if (students.containsKey(id)) {
                return "Error: Student ID '" + id + "' is already registered.";
            }
            if (fullName == null || fullName.isBlank()) {
                return "Error: Full name is required.";
            }
            if (email == null || !email.trim().toLowerCase(Locale.ROOT).endsWith("@ur.ac.rw")) {
                return "Error: Email must be a valid @ur.ac.rw address.";
            }
            if (campus == null) {
                return "Error: A recognized UR campus must be selected.";
            }
            if (yearOfStudy < 1 || yearOfStudy > 7) {
                return "Error: Year of study must be between 1 and 7.";
            }

            Student s = new Student(id, fullName, email, campus, yearOfStudy);
            students.put(id, s);
            return "Success: Registered student " + s.fullName + " (" + s.studentId + ").";
        }

        String createClub(String clubId, String name, String category, Campus homeCampus,
                          boolean crossCampusAllowed, int maxMembers, String description) {
            if (clubId == null || clubId.isBlank()) {
                return "Error: Club ID is required.";
            }
            String id = clubId.trim();
            if (clubs.containsKey(id)) {
                return "Error: Club ID '" + id + "' already exists.";
            }
            if (name == null || name.isBlank()) {
                return "Error: Club name is required.";
            }
            if (category == null || category.isBlank()) {
                return "Error: Club category is required.";
            }
            if (homeCampus == null) {
                return "Error: Home campus is required.";
            }
            if (maxMembers <= 0) {
                return "Error: Maximum members must be greater than zero.";
            }

            Club club = new Club(id, name, category, homeCampus, crossCampusAllowed, maxMembers,
                    description == null ? "" : description);
            clubs.put(id, club);
            return "Success: Created club '" + club.name + "' (" + club.clubId + ").";
        }

        /**
         * Discovery workflow:
         * - If selectedCampus is null ("All Campuses"), returns all clubs.
         * - If selectedCampus is specified, returns clubs whose homeCampus matches
         *   selectedCampus OR crossCampusAllowed is true.
         */
        List<Club> discoverClubs(Campus selectedCampus, String categoryFilter) {
            String cat = (categoryFilter == null) ? "All" : categoryFilter.trim();
            return clubs.values().stream()
                    .filter(c -> selectedCampus == null
                            || c.homeCampus == selectedCampus
                            || c.crossCampusAllowed)
                    .filter(c -> "All".equalsIgnoreCase(cat) || c.category.equalsIgnoreCase(cat))
                    .collect(Collectors.toList());
        }

        int countActiveMembers(String clubId) {
            return (int) memberships.values().stream()
                    .filter(m -> m.clubId.equals(clubId) && m.status == MembershipStatus.ACTIVE)
                    .count();
        }

        /**
         * Join club workflow (strict order):
         * 1. Existence Check (student & club)
         * 2. Campus Eligibility Check
         * 3. Duplicate Check (reactivate if LEFT)
         * 4. Capacity Check (active < maxMembers)
         */
        String joinClub(String studentId, String clubId) {
            // 1. Existence Check
            Student student = students.get(studentId);
            Club club = clubs.get(clubId);
            if (student == null && club == null) {
                return "Validation Failed [1. Existence]: Student '" + studentId + "' and Club '" + clubId + "' were not found.";
            }
            if (student == null) {
                return "Validation Failed [1. Existence]: Student '" + studentId + "' does not exist.";
            }
            if (club == null) {
                return "Validation Failed [1. Existence]: Club '" + clubId + "' does not exist.";
            }

            // 2. Campus Eligibility Check
            if (!club.crossCampusAllowed && student.campus != club.homeCampus) {
                return "Validation Failed [2. Campus Eligibility]: '" + club.name + "' is restricted to "
                        + club.homeCampus + "; student belongs to " + student.campus + ".";
            }

            // 3. Duplicate Check
            String mKey = key(studentId, clubId);
            Membership existing = memberships.get(mKey);
            if (existing != null && existing.status == MembershipStatus.ACTIVE) {
                return "Validation Failed [3. Duplicate]: Student is already an ACTIVE member of '" + club.name + "'.";
            }

            // 4. Capacity Check
            int activeCount = countActiveMembers(clubId);
            if (activeCount >= club.maxMembers) {
                return "Validation Failed [4. Capacity]: '" + club.name + "' is full ("
                        + activeCount + "/" + club.maxMembers + " active members).";
            }

            LocalDateTime now = LocalDateTime.now();
            if (existing != null && existing.status == MembershipStatus.LEFT) {
                existing.reactivate(now);
                return "Success: Reactivated membership in '" + club.name + "' for " + student.fullName + ".";
            }

            Membership created = new Membership(studentId, clubId, MembershipStatus.ACTIVE, now);
            memberships.put(mKey, created);
            return "Success: " + student.fullName + " joined '" + club.name + "'.";
        }

        /**
         * Leave club workflow:
         * 1. Verify ACTIVE membership exists
         * 2. Set status to LEFT, update updatedAt, seat opens immediately
         */
        String leaveClub(String studentId, String clubId) {
            if (!students.containsKey(studentId)) {
                return "Error: Student '" + studentId + "' not found.";
            }
            Club club = clubs.get(clubId);
            if (club == null) {
                return "Error: Club '" + clubId + "' not found.";
            }

            String mKey = key(studentId, clubId);
            Membership existing = memberships.get(mKey);
            if (existing == null || existing.status != MembershipStatus.ACTIVE) {
                return "Error: No ACTIVE membership found for student '" + studentId + "' in club '" + club.name + "'.";
            }

            existing.leave(LocalDateTime.now());
            return "Success: Left '" + club.name + "'. A seat is now open ("
                    + countActiveMembers(clubId) + "/" + club.maxMembers + " active).";
        }

        List<Membership> getActiveMembershipsForStudent(String studentId) {
            return memberships.values().stream()
                    .filter(m -> m.studentId.equals(studentId) && m.status == MembershipStatus.ACTIVE)
                    .collect(Collectors.toList());
        }

        List<Membership> getRosterForClub(String clubId, boolean activeOnly) {
            return memberships.values().stream()
                    .filter(m -> m.clubId.equals(clubId))
                    .filter(m -> !activeOnly || m.status == MembershipStatus.ACTIVE)
                    .collect(Collectors.toList());
        }

        List<Membership> getAllMemberships() {
            return new ArrayList<>(memberships.values());
        }

        Collection<Student> getAllStudents() {
            return students.values();
        }

        Collection<Club> getAllClubs() {
            return clubs.values();
        }

        Student getStudent(String id) {
            return students.get(id);
        }

        Club getClub(String id) {
            return clubs.get(id);
        }

        void seedSampleData() {
            registerStudent("223001001", "Uwimana Aline", "a.uwimana@ur.ac.rw", Campus.NYARUGENGE_CST, 3);
            registerStudent("223001002", "Niyonzima Eric", "e.niyonzima@ur.ac.rw", Campus.HUYE_CASS_CBE, 2);
            registerStudent("223001003", "Mukamana Diane", "d.mukamana@ur.ac.rw", Campus.REMERA_CMHS, 4);
            registerStudent("223001004", "Habimana Jean", "j.habimana@ur.ac.rw", Campus.BUSOGO_CAFF, 1);

            createClub("CLB-CST-01", "CST Software & AI Guild", "Technology", Campus.NYARUGENGE_CST, false, 3,
                    "Hands-on coding, open source, and AI workshops at CST.");
            createClub("CLB-NAT-01", "UR National Debate Society", "Debate", Campus.HUYE_CASS_CBE, true, 5,
                    "Open to students across all UR campuses for public speaking and debate.");
            createClub("CLB-CMHS-01", "CMHS Community Health Outreach", "Health", Campus.REMERA_CMHS, false, 4,
                    "Campus-based health awareness and wellness initiatives.");
            createClub("CLB-NAT-02", "UR Smart Agribusiness Network", "Agribusiness", Campus.BUSOGO_CAFF, true, 4,
                    "Cross-campus student collaboration on sustainable agriculture.");

            joinClub("223001001", "CLB-CST-01");
            joinClub("223001001", "CLB-NAT-01");
            joinClub("223001002", "CLB-NAT-01");
        }
    }

    // ==================== SWING UI ====================

    private final ClubPlatformEngine engine = new ClubPlatformEngine();

    // Shared UI components refreshed on state changes
    private JComboBox<Student> cbActiveStudent;
    private JComboBox<Object> cbFilterCampus; // Campus or "All Campuses"
    private JComboBox<String> cbFilterCategory;

    private DefaultTableModel discoveryTableModel;
    private JTable discoveryTable;

    private DefaultTableModel myMembershipsModel;
    private JTable myMembershipsTable;

    private JComboBox<Club> cbLeaderClub;
    private JCheckBox chkLeaderActiveOnly;
    private DefaultTableModel rosterTableModel;

    private DefaultTableModel adminAuditModel;
    private JTextArea statusLogArea;

    public UrClubsSwingApp() {
        super("University of Rwanda (UR) — Student Clubs Platform");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 760);
        setLocationRelativeTo(null);

        engine.seedSampleData();
        initComponents();
        refreshAllViews();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Top Header + Active Student Selector
        JPanel topBar = new JPanel(new BorderLayout(10, 8));
        JLabel titleLabel = new JLabel("University of Rwanda — Student Clubs Platform");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));

        JPanel studentBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        studentBar.add(new JLabel("Active Student:"));
        cbActiveStudent = new JComboBox<>();
        cbActiveStudent.setPreferredSize(new Dimension(340, 28));
        cbActiveStudent.addActionListener(e -> refreshStudentMemberships());
        studentBar.add(cbActiveStudent);

        topBar.add(titleLabel, BorderLayout.WEST);
        topBar.add(studentBar, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        // Role Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("UR Student Portal", buildStudentTab());
        tabs.addTab("Club Leader / Coordinator", buildLeaderTab());
        tabs.addTab("Platform Administrator", buildAdminTab());

        // Bottom Activity / Validation Feedback Log
        statusLogArea = new JTextArea(5, 80);
        statusLogArea.setEditable(false);
        statusLogArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JPanel logPanel = new JPanel(new BorderLayout(4, 4));
        logPanel.setBorder(BorderFactory.createTitledBorder("System & Validation Feedback"));
        logPanel.add(new JScrollPane(statusLogArea), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tabs, logPanel);
        splitPane.setResizeWeight(0.78);
        root.add(splitPane, BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel buildStudentTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));

        // Discovery filter controls
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filterBar.setBorder(BorderFactory.createTitledBorder("Discover Clubs"));

        filterBar.add(new JLabel("Campus Filter:"));
        cbFilterCampus = new JComboBox<>();
        cbFilterCampus.addItem("All Campuses");
        for (Campus c : Campus.values()) {
            cbFilterCampus.addItem(c);
        }
        cbFilterCampus.addActionListener(e -> refreshDiscoveryTable());
        filterBar.add(cbFilterCampus);

        filterBar.add(new JLabel("Category:"));
        cbFilterCategory = new JComboBox<>(new String[]{"All", "Technology", "Debate", "Health", "Agribusiness", "Sports", "Arts & Culture"});
        cbFilterCategory.setEditable(true);
        cbFilterCategory.addActionListener(e -> refreshDiscoveryTable());
        filterBar.add(cbFilterCategory);

        JButton btnJoin = new JButton("Join Selected Club");
        btnJoin.addActionListener(e -> handleJoinSelectedClub());
        filterBar.add(btnJoin);

        // Discovery Table
        discoveryTableModel = new DefaultTableModel(
                new String[]{"Club ID", "Name", "Category", "Home Campus", "Cross-Campus", "Seats (Active/Max)", "Description"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        discoveryTable = new JTable(discoveryTableModel);
        discoveryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel topSection = new JPanel(new BorderLayout(4, 4));
        topSection.add(filterBar, BorderLayout.NORTH);
        topSection.add(new JScrollPane(discoveryTable), BorderLayout.CENTER);

        // Active Memberships Table + Leave Action
        JPanel bottomSection = new JPanel(new BorderLayout(4, 4));
        bottomSection.setBorder(BorderFactory.createTitledBorder("My Active Memberships"));

        myMembershipsModel = new DefaultTableModel(
                new String[]{"Club ID", "Club Name", "Campus", "Status", "Joined At", "Updated At"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        myMembershipsTable = new JTable(myMembershipsModel);
        myMembershipsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel leaveBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnLeave = new JButton("Leave Selected Club");
        btnLeave.addActionListener(e -> handleLeaveSelectedClub());
        leaveBar.add(btnLeave);

        bottomSection.add(new JScrollPane(myMembershipsTable), BorderLayout.CENTER);
        bottomSection.add(leaveBar, BorderLayout.SOUTH);

        JSplitPane centerSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topSection, bottomSection);
        centerSplit.setResizeWeight(0.60);
        panel.add(centerSplit, BorderLayout.CENTER);

        return panel;
    }

    private JPanel buildLeaderTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));

        // Create Club Form
        JPanel createForm = new JPanel(new GridBagLayout());
        createForm.setBorder(BorderFactory.createTitledBorder("Create New Club"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtClubId = new JTextField(12);
        JTextField txtClubName = new JTextField(18);
        JTextField txtCategory = new JTextField("Technology", 12);
        JComboBox<Campus> cbHomeCampus = new JComboBox<>(Campus.values());
        JTextField txtMaxMembers = new JTextField("20", 6);
        JCheckBox chkCrossCampus = new JCheckBox("Allow Cross-Campus Members", true);
        JTextField txtDesc = new JTextField(26);
        JButton btnCreateClub = new JButton("Create Club");

        int row = 0;
        addField(createForm, gbc, row, 0, "Club ID:", txtClubId);
        addField(createForm, gbc, row, 2, "Club Name:", txtClubName);
        addField(createForm, gbc, row, 4, "Category:", txtCategory);
        row++;
        addField(createForm, gbc, row, 0, "Home Campus:", cbHomeCampus);
        addField(createForm, gbc, row, 2, "Max Members:", txtMaxMembers);
        gbc.gridx = 4; gbc.gridy = row; gbc.gridwidth = 2;
        createForm.add(chkCrossCampus, gbc);
        gbc.gridwidth = 1;
        row++;
        addField(createForm, gbc, row, 0, "Description:", txtDesc);
        gbc.gridx = 4; gbc.gridy = row; gbc.gridwidth = 2;
        createForm.add(btnCreateClub, gbc);
        gbc.gridwidth = 1;

        btnCreateClub.addActionListener(e -> {
            try {
                int max = Integer.parseInt(txtMaxMembers.getText().trim());
                String res = engine.createClub(
                        txtClubId.getText(),
                        txtClubName.getText(),
                        txtCategory.getText(),
                        (Campus) cbHomeCampus.getSelectedItem(),
                        chkCrossCampus.isSelected(),
                        max,
                        txtDesc.getText()
                );
                log(res);
                if (res.startsWith("Success")) {
                    txtClubId.setText("");
                    txtClubName.setText("");
                    txtDesc.setText("");
                    refreshAllViews();
                }
            } catch (NumberFormatException ex) {
                log("Error: Max members must be a valid integer.");
            }
        });

        // Roster Monitor Panel
        JPanel rosterPanel = new JPanel(new BorderLayout(4, 4));
        rosterPanel.setBorder(BorderFactory.createTitledBorder("Club Roster Monitor"));

        JPanel rosterControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        rosterControls.add(new JLabel("Select Club:"));
        cbLeaderClub = new JComboBox<>();
        cbLeaderClub.setPreferredSize(new Dimension(320, 26));
        cbLeaderClub.addActionListener(e -> refreshRosterTable());
        rosterControls.add(cbLeaderClub);

        chkLeaderActiveOnly = new JCheckBox("Active Members Only", true);
        chkLeaderActiveOnly.addActionListener(e -> refreshRosterTable());
        rosterControls.add(chkLeaderActiveOnly);

        rosterTableModel = new DefaultTableModel(
                new String[]{"Student ID", "Student Name", "Email", "Campus", "Year", "Status", "Joined At", "Updated At"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        rosterPanel.add(rosterControls, BorderLayout.NORTH);
        rosterPanel.add(new JScrollPane(new JTable(rosterTableModel)), BorderLayout.CENTER);

        panel.add(createForm, BorderLayout.NORTH);
        panel.add(rosterPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildAdminTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));

        // Register Student Panel
        JPanel regForm = new JPanel(new GridBagLayout());
        regForm.setBorder(BorderFactory.createTitledBorder("Register UR Student Account"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtSid = new JTextField(12);
        JTextField txtName = new JTextField(18);
        JTextField txtEmail = new JTextField(20);
        JComboBox<Campus> cbCampus = new JComboBox<>(Campus.values());
        JSpinner spYear = new JSpinner(new SpinnerNumberModel(1, 1, 7, 1));
        JButton btnRegister = new JButton("Register Student");

        addField(regForm, gbc, 0, 0, "Student ID:", txtSid);
        addField(regForm, gbc, 0, 2, "Full Name:", txtName);
        addField(regForm, gbc, 0, 4, "UR Email:", txtEmail);
        addField(regForm, gbc, 1, 0, "Campus:", cbCampus);
        addField(regForm, gbc, 1, 2, "Year (1-7):", spYear);
        gbc.gridx = 4; gbc.gridy = 1; gbc.gridwidth = 2;
        regForm.add(btnRegister, gbc);
        gbc.gridwidth = 1;

        btnRegister.addActionListener(e -> {
            String res = engine.registerStudent(
                    txtSid.getText(),
                    txtName.getText(),
                    txtEmail.getText(),
                    (Campus) cbCampus.getSelectedItem(),
                    (Integer) spYear.getValue()
            );
            log(res);
            if (res.startsWith("Success")) {
                txtSid.setText("");
                txtName.setText("");
                txtEmail.setText("");
                refreshAllViews();
            }
        });

        // Membership Audit Table
        JPanel auditPanel = new JPanel(new BorderLayout(4, 4));
        auditPanel.setBorder(BorderFactory.createTitledBorder("Membership Audit Log (All Records)"));

        adminAuditModel = new DefaultTableModel(
                new String[]{"Student ID", "Student Name", "Club ID", "Club Name", "Status", "Joined At", "Updated At"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        auditPanel.add(new JScrollPane(new JTable(adminAuditModel)), BorderLayout.CENTER);

        panel.add(regForm, BorderLayout.NORTH);
        panel.add(auditPanel, BorderLayout.CENTER);
        return panel;
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, int col, String label, Component comp) {
        gbc.gridx = col;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = col + 1;
        gbc.gridy = row;
        gbc.weightx = 1;
        panel.add(comp, gbc);
    }

    private Student getSelectedStudent() {
        return (Student) cbActiveStudent.getSelectedItem();
    }

    private void handleJoinSelectedClub() {
        Student student = getSelectedStudent();
        int row = discoveryTable.getSelectedRow();
        if (student == null) {
            log("Error: No active student selected.");
            return;
        }
        if (row < 0) {
            log("Error: Please select a club from the discovery table.");
            return;
        }
        String clubId = discoveryTableModel.getValueAt(row, 0).toString();
        String result = engine.joinClub(student.studentId, clubId);
        log(result);
        refreshAllViews();
    }

    private void handleLeaveSelectedClub() {
        Student student = getSelectedStudent();
        int row = myMembershipsTable.getSelectedRow();
        if (student == null) {
            log("Error: No active student selected.");
            return;
        }
        if (row < 0) {
            log("Error: Please select one of your active memberships to leave.");
            return;
        }
        String clubId = myMembershipsModel.getValueAt(row, 0).toString();
        String result = engine.leaveClub(student.studentId, clubId);
        log(result);
        refreshAllViews();
    }

    private void refreshAllViews() {
        Student prevStudent = getSelectedStudent();
        cbActiveStudent.removeAllItems();
        for (Student s : engine.getAllStudents()) {
            cbActiveStudent.addItem(s);
        }
        if (prevStudent != null && engine.getStudent(prevStudent.studentId) != null) {
            cbActiveStudent.setSelectedItem(engine.getStudent(prevStudent.studentId));
        }

        Club prevClub = (Club) cbLeaderClub.getSelectedItem();
        cbLeaderClub.removeAllItems();
        for (Club c : engine.getAllClubs()) {
            cbLeaderClub.addItem(c);
        }
        if (prevClub != null && engine.getClub(prevClub.clubId) != null) {
            cbLeaderClub.setSelectedItem(engine.getClub(prevClub.clubId));
        }

        refreshDiscoveryTable();
        refreshStudentMemberships();
        refreshRosterTable();
        refreshAdminAuditTable();
    }

    private void refreshDiscoveryTable() {
        Object campusObj = cbFilterCampus.getSelectedItem();
        Campus selectedCampus = (campusObj instanceof Campus) ? (Campus) campusObj : null;
        String category = cbFilterCategory.getEditor().getItem() != null
                ? cbFilterCategory.getEditor().getItem().toString()
                : "All";

        discoveryTableModel.setRowCount(0);
        for (Club c : engine.discoverClubs(selectedCampus, category)) {
            int activeCount = engine.countActiveMembers(c.clubId);
            discoveryTableModel.addRow(new Object[]{
                    c.clubId,
                    c.name,
                    c.category,
                    c.homeCampus.toString(),
                    c.crossCampusAllowed ? "Yes" : "No",
                    activeCount + "/" + c.maxMembers,
                    c.description
            });
        }
    }

    private void refreshStudentMemberships() {
        myMembershipsModel.setRowCount(0);
        Student student = getSelectedStudent();
        if (student == null) return;

        for (Membership m : engine.getActiveMembershipsForStudent(student.studentId)) {
            Club c = engine.getClub(m.clubId);
            myMembershipsModel.addRow(new Object[]{
                    m.clubId,
                    c != null ? c.name : m.clubId,
                    c != null ? c.homeCampus.toString() : "-",
                    m.status.name(),
                    m.joinedAt.format(TS_FMT),
                    m.updatedAt.format(TS_FMT)
            });
        }
    }

    private void refreshRosterTable() {
        rosterTableModel.setRowCount(0);
        Club selectedClub = (Club) cbLeaderClub.getSelectedItem();
        if (selectedClub == null) return;

        boolean activeOnly = chkLeaderActiveOnly.isSelected();
        for (Membership m : engine.getRosterForClub(selectedClub.clubId, activeOnly)) {
            Student s = engine.getStudent(m.studentId);
            rosterTableModel.addRow(new Object[]{
                    m.studentId,
                    s != null ? s.fullName : "Unknown",
                    s != null ? s.email : "-",
                    s != null ? s.campus.toString() : "-",
                    s != null ? s.yearOfStudy : "-",
                    m.status.name(),
                    m.joinedAt.format(TS_FMT),
                    m.updatedAt.format(TS_FMT)
            });
        }
    }

    private void refreshAdminAuditTable() {
        adminAuditModel.setRowCount(0);
        for (Membership m : engine.getAllMemberships()) {
            Student s = engine.getStudent(m.studentId);
            Club c = engine.getClub(m.clubId);
            adminAuditModel.addRow(new Object[]{
                    m.studentId,
                    s != null ? s.fullName : "Unknown",
                    m.clubId,
                    c != null ? c.name : "Unknown",
                    m.status.name(),
                    m.joinedAt.format(TS_FMT),
                    m.updatedAt.format(TS_FMT)
            });
        }
    }

    private void log(String message) {
        String line = "[" + LocalDateTime.now().format(TS_FMT) + "] " + message + "\n";
        statusLogArea.append(line);
        statusLogArea.setCaretPosition(statusLogArea.getDocument().getLength());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new UrClubsSwingApp().setVisible(true);
        });
    }
}