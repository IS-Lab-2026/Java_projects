package campusfix;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

final class CampusFixFrame extends JFrame {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter
            .ofPattern("dd MMM uuuu, HH:mm:ss", Locale.ENGLISH)
            .withZone(ZoneId.systemDefault());

    private final TicketManager manager;
    private final JPanel pageHost = new JPanel(new BorderLayout());
    private final DatabaseStatusPanel databaseStatus = new DatabaseStatusPanel();

    CampusFixFrame(TicketManager manager) {
        super("CampusFix");
        this.manager = manager;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel content = new JPanel(new BorderLayout());
        content.add(pageHost, BorderLayout.CENTER);
        content.add(databaseStatus, BorderLayout.SOUTH);
        setContentPane(content);
        setMinimumSize(new Dimension(760, 590));
        setSize(960, 660);
        setLocationRelativeTo(null);
        showWelcome();
        databaseStatus.startMonitoring();
    }

    @Override
    public void dispose() {
        databaseStatus.stopMonitoring();
        super.dispose();
    }

    private void showWelcome() {
        manager.logout();
        WelcomePanel panel = new WelcomePanel();
        panel.adminButton.addActionListener(event -> showLogin(TicketManager.Role.ADMIN));
        panel.studentButton.addActionListener(event -> showLogin(TicketManager.Role.STUDENT));
        panel.exitButton.addActionListener(event -> dispose());
        showPage(panel, null);
    }

    private void showLogin(TicketManager.Role role) {
        manager.logout();
        LoginPanel panel = new LoginPanel();
        panel.headingLabel.setText(role + " Login");
        panel.usernameLabel.setLabelFor(panel.usernameField);
        panel.passwordLabel.setLabelFor(panel.passwordField);
        panel.backButton.addActionListener(event -> showWelcome());
        panel.signInButton.addActionListener(event -> signIn(role, panel));
        showPage(panel, panel.signInButton);
        SwingUtilities.invokeLater(panel.usernameField::requestFocusInWindow);
    }

    private void signIn(TicketManager.Role role, LoginPanel panel) {
        char[] password = panel.passwordField.getPassword();
        try {
            if (manager.login(role, panel.usernameField.getText(), password)) {
                if (role == TicketManager.Role.ADMIN) {
                    showAdminDashboard();
                } else {
                    showStudentDashboard();
                }
            } else {
                error(this, "Check your username, password, and selected role.");
                panel.passwordField.setText("");
                panel.passwordField.requestFocusInWindow();
            }
        } catch (IllegalStateException ex) {
            manager.logout();
            error(this, ex.getMessage());
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private void showAdminDashboard() {
        AdminDashboardPanel panel = new AdminDashboardPanel();
        TicketTable table = new TicketTable(panel.ticketTable, true);
        panel.searchLabel.setLabelFor(panel.searchField);
        panel.statusFilter.getAccessibleContext().setAccessibleName("Filter by status");

        Runnable refresh = () -> {
            List<FaultTicket> tickets = manager.visibleTickets();
            panel.totalValue.setText(Integer.toString(tickets.size()));
            panel.openValue.setText(count(tickets, TicketStatus.OPEN));
            panel.progressValue.setText(count(tickets, TicketStatus.IN_PROGRESS));
            panel.resolvedValue.setText(count(tickets, TicketStatus.RESOLVED));
            String query = panel.searchField.getText().strip().toLowerCase(Locale.ROOT);
            String statusFilter = (String) panel.statusFilter.getSelectedItem();
            table.show(tickets.stream().filter(ticket -> matches(ticket, query, statusFilter)).toList());
        };

        bindSelection(panel.ticketTable, table, panel.selectionLabel, panel.detailsButton,
                panel.assignButton, panel.closeButton);
        panel.detailsButton.addActionListener(event -> showDetails(table.selected(), true));
        panel.assignButton.addActionListener(event -> showAssignment(table.selected(), refresh));
        panel.closeButton.addActionListener(event -> showClose(table.selected(), refresh));
        panel.reportButton.addActionListener(event -> showReport(refresh));
        panel.backButton.addActionListener(event -> showLogin(TicketManager.Role.ADMIN));
        panel.logoutButton.addActionListener(event -> showWelcome());
        panel.statusFilter.addActionListener(event -> refresh.run());
        panel.searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { refresh.run(); }
            @Override public void removeUpdate(DocumentEvent event) { refresh.run(); }
            @Override public void changedUpdate(DocumentEvent event) { refresh.run(); }
        });
        panel.clearButton.addActionListener(event -> {
            panel.searchField.setText("");
            panel.statusFilter.setSelectedIndex(0);
        });

        refresh.run();
        showPage(panel, null);
    }

    private void showStudentDashboard() {
        StudentDashboardPanel panel = new StudentDashboardPanel();
        TicketTable table = new TicketTable(panel.ticketTable, false);
        Runnable refresh = () -> table.show(manager.visibleTickets());
        panel.subtitleLabel.setText("Signed in as " + manager.username());
        bindSelection(panel.ticketTable, table, panel.selectionLabel, panel.detailsButton);
        panel.detailsButton.addActionListener(event -> showDetails(table.selected(), false));
        panel.reportButton.addActionListener(event -> showReport(refresh));
        panel.backButton.addActionListener(event -> showLogin(TicketManager.Role.STUDENT));
        panel.logoutButton.addActionListener(event -> showWelcome());
        refresh.run();
        showPage(panel, null);
    }

    private void showReport(Runnable refresh) {
        ReportFaultPanel panel = new ReportFaultPanel();
        panel.locationLabel.setLabelFor(panel.locationField);
        panel.categoryLabel.setLabelFor(panel.categoryBox);
        panel.urgencyLabel.setLabelFor(panel.urgencyBox);
        panel.descriptionLabel.setLabelFor(panel.descriptionArea);
        panel.urgencyBox.setSelectedItem("Medium");
        showDialog("Report a Fault", panel, panel.backButton, panel.submitButton, dialog -> {
            FaultTicket ticket = manager.report(panel.locationField.getText(),
                    (String) panel.categoryBox.getSelectedItem(), (String) panel.urgencyBox.getSelectedItem(),
                    panel.descriptionArea.getText());
            dialog.dispose();
            refresh.run();
            JOptionPane.showMessageDialog(this, "Ticket " + ticket.id() + " was reported.",
                    "Fault reported", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    private void showDetails(FaultTicket ticket, boolean admin) {
        if (ticket == null) {
            return;
        }
        TicketDetailsPanel panel = new TicketDetailsPanel();
        StringBuilder details = new StringBuilder();
        details.append("Ticket ID: ").append(ticket.id())
                .append("\nBuilding / room: ").append(ticket.location())
                .append("\nCategory: ").append(ticket.category())
                .append("\nUrgency: ").append(ticket.urgency())
                .append("\nStatus: ").append(ticket.status())
                .append("\nReported at: ").append(formatDate(ticket.reportedAt()));
        if (admin) {
            details.append("\nReported by: ").append(ticket.reporter())
                    .append("\nTechnician: ").append(TicketTable.technician(ticket));
        }
        if (ticket.resolvedAt() != null) {
            details.append("\nResolved at: ").append(formatDate(ticket.resolvedAt()));
            if (admin) {
                Duration duration = ticket.resolutionDuration();
                details.append("\nResolution time: ")
                        .append(String.format("%d h %02d m %02d s", duration.toHours(),
                                duration.toMinutesPart(), duration.toSecondsPart()))
                        .append("\nReplacement cost: ").append(ticket.replacementCost().toPlainString());
            }
        }
        details.append("\n\nDescription\n").append(ticket.description());
        panel.detailsArea.setText(details.toString());
        panel.detailsArea.setCaretPosition(0);
        showDialog("Ticket Details", panel, panel.backButton, null, null);
    }

    private void showAssignment(FaultTicket ticket, Runnable refresh) {
        if (ticket == null) {
            return;
        }
        AssignmentPanel panel = new AssignmentPanel();
        panel.ticketLabel.setText(ticket.id() + "  ·  " + ticket.location());
        panel.technicianLabel.setLabelFor(panel.technicianField);
        panel.statusLabel.setLabelFor(panel.statusBox);
        panel.technicianField.setText(ticket.technician());
        panel.statusBox.setSelectedItem(ticket.status().toString());
        showDialog("Assign / Update Ticket", panel, panel.backButton, panel.submitButton, dialog -> {
            TicketStatus status = switch ((String) panel.statusBox.getSelectedItem()) {
                case "Open" -> TicketStatus.OPEN;
                case "In Progress" -> TicketStatus.IN_PROGRESS;
                default -> throw new IllegalArgumentException("Choose Open or In Progress.");
            };
            manager.assignAndUpdate(ticket.id(), panel.technicianField.getText(), status);
            dialog.dispose();
            refresh.run();
        });
    }

    private void showClose(FaultTicket ticket, Runnable refresh) {
        if (ticket == null) {
            return;
        }
        CloseTicketPanel panel = new CloseTicketPanel();
        panel.ticketLabel.setText(ticket.id() + "  ·  " + ticket.location());
        panel.costLabel.setLabelFor(panel.costField);
        showDialog("Close Ticket", panel, panel.backButton, panel.submitButton, dialog -> {
            String text = panel.costField.getText().strip();
            if (!text.matches("[0-9]+(\\.[0-9]{1,2})?")) {
                throw new IllegalArgumentException("Enter a non-negative amount, for example 0 or 2500.50.");
            }
            manager.resolve(ticket.id(), new BigDecimal(text));
            dialog.dispose();
            refresh.run();
        });
    }

    private void showDialog(String title, JPanel panel, JButton back, JButton submit,
            Consumer<JDialog> action) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        back.addActionListener(event -> dialog.dispose());
        if (submit != null) {
            submit.addActionListener(event -> {
                try {
                    action.accept(dialog);
                } catch (IllegalArgumentException | IllegalStateException ex) {
                    error(dialog, ex.getMessage());
                }
            });
            dialog.getRootPane().setDefaultButton(submit);
        }
        dialog.setContentPane(panel);
        dialog.pack();
        dialog.setMinimumSize(dialog.getSize());
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showPage(JPanel panel, JButton defaultButton) {
        pageHost.removeAll();
        pageHost.add(panel, BorderLayout.CENTER);
        getRootPane().setDefaultButton(defaultButton);
        pageHost.revalidate();
        pageHost.repaint();
    }

    private static void bindSelection(JTable tableView, TicketTable table, JLabel selection,
            JButton details, JButton... managementButtons) {
        Runnable update = () -> {
            FaultTicket ticket = table.selected();
            boolean active = ticket != null && ticket.status() != TicketStatus.RESOLVED;
            selection.setText(ticket == null ? "Select a ticket to view its details."
                    : "Selected ticket: " + ticket.id());
            details.setEnabled(ticket != null);
            for (JButton button : managementButtons) {
                button.setEnabled(active);
            }
        };
        tableView.getSelectionModel().addListSelectionListener(event -> update.run());
        update.run();
    }

    private static boolean matches(FaultTicket ticket, String query, String statusFilter) {
        String status = ticket.status().toString().toLowerCase(Locale.ROOT);
        boolean matchesStatus = "All statuses".equals(statusFilter) || ticket.status().toString().equals(statusFilter);
        return matchesStatus && (ticket.id().toLowerCase(Locale.ROOT).contains(query)
                || ticket.location().toLowerCase(Locale.ROOT).contains(query) || status.contains(query));
    }

    private static String count(List<FaultTicket> tickets, TicketStatus status) {
        return Long.toString(tickets.stream().filter(ticket -> ticket.status() == status).count());
    }

    static String formatDate(Instant time) {
        return DATE_TIME.format(time);
    }

    private static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "CampusFix", JOptionPane.ERROR_MESSAGE);
    }
}
