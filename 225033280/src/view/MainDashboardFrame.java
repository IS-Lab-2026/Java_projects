/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

/**
 *
 * @author Gueest
 */
import controller.BloodBankController;
import model.*;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
public class MainDashboardFrame extends JFrame{
    private final BloodBankController ctrl;
    private final JLabel lblAlerts = new JLabel();

    private final DefaultTableModel donorModel = new DefaultTableModel(
        new String[]{"ID", "Name", "Group", "Phone", "Location", "Last Donation", "Active"}, 0);
    private final DefaultTableModel stockModel = new DefaultTableModel(
        new String[]{"Unit ID", "Code", "Donor", "Group", "Component", "Expires", "Test", "Status"}, 0);
    private final DefaultTableModel reqModel = new DefaultTableModel(
        new String[]{"Req ID", "Hospital", "Patient Ref", "Group", "Component", "Units", "Urgency", "Status"}, 0);
    private final DefaultTableModel auditModel = new DefaultTableModel(
        new String[]{"Log ID", "Actor", "Action", "Details", "Timestamp"}, 0);

    public MainDashboardFrame(User user) {
        this.ctrl = new BloodBankController(user);
        setTitle("BBMS - " + user.getFullName() + " (" + user.getRole() + ")");
        setSize(1020, 680);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        top.add(lblAlerts, BorderLayout.WEST);
        JButton btnRefresh = new JButton("Refresh All");
        btnRefresh.addActionListener(e -> refreshAll());
        top.add(btnRefresh, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        String role = user.getRole();

        if ("ADMIN".equals(role) || "STAFF".equals(role)) {
            tabs.add("Donors & Screening", buildDonorTab());
            tabs.add("Stock & Quarantine", buildStockTab());
            tabs.add("Requests & Issuing", buildRequestTab());
        } else if ("HOSPITAL".equals(role)) {
            tabs.add("Requests & Issuing", buildRequestTab());
        } else {
            tabs.add("Donor Directory", buildDonorTab());
        }

        if ("ADMIN".equals(role)) {
            tabs.add("Audit & Users", buildAdminTab());
        }

        add(tabs, BorderLayout.CENTER);
        refreshAll();
    }

    private JPanel buildDonorTab() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        JTable table = new JTable(donorModel);
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel forms = new JPanel(new GridLayout(1, 2, 10, 10));

        // Add Donor
        JPanel addPanel = new JPanel(new GridLayout(6, 2, 4, 4));
        addPanel.setBorder(BorderFactory.createTitledBorder("Register Donor"));
        JTextField txtName = new JTextField(), txtPhone = new JTextField(), txtLoc = new JTextField(), txtNotes = new JTextField();
        JComboBox<String> cmbGroup = new JComboBox<>(new String[]{"O-","O+","A-","A+","B-","B+","AB-","AB+"});
        JButton btnAdd = new JButton("Save Donor");
        addPanel.add(new JLabel("Name:")); addPanel.add(txtName);
        addPanel.add(new JLabel("Group:")); addPanel.add(cmbGroup);
        addPanel.add(new JLabel("Phone:")); addPanel.add(txtPhone);
        addPanel.add(new JLabel("Location:")); addPanel.add(txtLoc);
        addPanel.add(new JLabel("Notes:")); addPanel.add(txtNotes);
        addPanel.add(new JLabel("")); addPanel.add(btnAdd);
        btnAdd.addActionListener(e -> {
            try {
                ctrl.addDonor(txtName.getText(), (String) cmbGroup.getSelectedItem(), txtPhone.getText(), txtLoc.getText(), txtNotes.getText());
                refreshAll();
            } catch (Exception ex) { showErr(ex); }
        });

        // Screen & Record Donation
        JPanel scrPanel = new JPanel(new GridLayout(7, 2, 4, 4));
        scrPanel.setBorder(BorderFactory.createTitledBorder("Screening & Donation"));
        JTextField txtDonorId = new JTextField(), txtWt = new JTextField("62"), txtHb = new JTextField("14.0"),
                   txtSys = new JTextField("120"), txtDia = new JTextField("80"), txtCode = new JTextField("UNIT-" + System.currentTimeMillis() % 10000);
        JComboBox<String> cmbComp = new JComboBox<>(new String[]{"WHOLE_BLOOD","RED_CELLS","PLASMA","PLATELETS"});
        JCheckBox chkQ = new JCheckBox("Questionnaire Passed", true);
        JButton btnScreen = new JButton("Screen & Record");
        scrPanel.add(new JLabel("Donor ID:")); scrPanel.add(txtDonorId);
        scrPanel.add(new JLabel("Weight / Hb:")); scrPanel.add(wrapTwo(txtWt, txtHb));
        scrPanel.add(new JLabel("BP Sys / Dia:")); scrPanel.add(wrapTwo(txtSys, txtDia));
        scrPanel.add(new JLabel("Unit Code:")); scrPanel.add(txtCode);
        scrPanel.add(new JLabel("Component:")); scrPanel.add(cmbComp);
        scrPanel.add(chkQ); scrPanel.add(btnScreen);
        btnScreen.addActionListener(e -> {
            try {
                String res = ctrl.screenAndDonate(
                    Integer.parseInt(txtDonorId.getText().trim()),
                    Double.parseDouble(txtWt.getText().trim()),
                    Double.parseDouble(txtHb.getText().trim()),
                    Integer.parseInt(txtSys.getText().trim()),
                    Integer.parseInt(txtDia.getText().trim()),
                    chkQ.isSelected(),
                    txtCode.getText().trim(),
                    (String) cmbComp.getSelectedItem()
                );
                JOptionPane.showMessageDialog(this, res);
                refreshAll();
            } catch (Exception ex) { showErr(ex); }
        });

        forms.add(addPanel);
        forms.add(scrPanel);
        root.add(forms, BorderLayout.SOUTH);
        return root;
    }

    private JPanel buildStockTab() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        JTable table = new JTable(stockModel);
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField txtUnitId = new JTextField(8);
        JButton btnPass = new JButton("Test PASSED → Release");
        JButton btnFail = new JButton("Test FAILED → Discard");
        actions.add(new JLabel("Unit ID:")); actions.add(txtUnitId);
        actions.add(btnPass); actions.add(btnFail);

        btnPass.addActionListener(e -> release(txtUnitId.getText(), true));
        btnFail.addActionListener(e -> release(txtUnitId.getText(), false));
        root.add(actions, BorderLayout.SOUTH);
        return root;
    }

    private void release(String idText, boolean passed) {
        try {
            ctrl.releaseUnit(Integer.parseInt(idText.trim()), passed);
            refreshAll();
        } catch (Exception ex) { showErr(ex); }
    }

    private JPanel buildRequestTab() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        JTable table = new JTable(reqModel);
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        JPanel create = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField txtHosp = new JTextField(ctrl.getCurrentUser().getFacilityName() != null ? ctrl.getCurrentUser().getFacilityName() : "Kigali Hospital", 12);
        JTextField txtPat = new JTextField("PT-001", 8);
        JComboBox<String> cmbG = new JComboBox<>(new String[]{"O-","O+","A-","A+","B-","B+","AB-","AB+"});
        JComboBox<String> cmbC = new JComboBox<>(new String[]{"RED_CELLS","WHOLE_BLOOD","PLASMA","PLATELETS"});
        JTextField txtUnits = new JTextField("1", 4);
        JComboBox<String> cmbUrg = new JComboBox<>(new String[]{"NORMAL","URGENT","EMERGENCY"});
        JButton btnReq = new JButton("Submit Request");
        create.add(new JLabel("Hospital:")); create.add(txtHosp);
        create.add(new JLabel("Patient:")); create.add(txtPat);
        create.add(cmbG); create.add(cmbC); create.add(txtUnits); create.add(cmbUrg); create.add(btnReq);
        btnReq.addActionListener(e -> {
            try {
                ctrl.submitRequest(txtHosp.getText(), txtPat.getText(), (String) cmbG.getSelectedItem(),
                    (String) cmbC.getSelectedItem(), Integer.parseInt(txtUnits.getText().trim()), (String) cmbUrg.getSelectedItem());
                refreshAll();
            } catch (Exception ex) { showErr(ex); }
        });

        JPanel staffOps = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField txtReqId = new JTextField(6);
        JButton btnApprove = new JButton("Approve");
        JButton btnReject = new JButton("Reject");
        JButton btnIssue = new JButton("Issue Compatible Units");
        staffOps.add(new JLabel("Request ID:")); staffOps.add(txtReqId);
        staffOps.add(btnApprove); staffOps.add(btnReject); staffOps.add(btnIssue);

        btnApprove.addActionListener(e -> {
            try { ctrl.setRequestStatus(Integer.parseInt(txtReqId.getText().trim()), "APPROVED"); refreshAll(); }
            catch (Exception ex) { showErr(ex); }
        });
        btnReject.addActionListener(e -> {
            try { ctrl.setRequestStatus(Integer.parseInt(txtReqId.getText().trim()), "REJECTED"); refreshAll(); }
            catch (Exception ex) { showErr(ex); }
        });
        btnIssue.addActionListener(e -> {
            try {
                List<String> issued = ctrl.issueRequest(Integer.parseInt(txtReqId.getText().trim()));
                JOptionPane.showMessageDialog(this, "Issue Slip - Units: " + issued);
                refreshAll();
            } catch (Exception ex) { showErr(ex); }
        });

        bottom.add(create, BorderLayout.NORTH);
        if (!"HOSPITAL".equals(ctrl.getCurrentUser().getRole())) {
            bottom.add(staffOps, BorderLayout.SOUTH);
        }
        root.add(bottom, BorderLayout.SOUTH);
        return root;
    }

    private JPanel buildAdminTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JScrollPane(new JTable(auditModel)), BorderLayout.CENTER);
        return p;
    }

    private void refreshAll() {
        try {
            lblAlerts.setText(ctrl.buildAlertsSummary("RED_CELLS"));

            donorModel.setRowCount(0);
            for (Donor d : ctrl.searchDonors("ALL", "", false)) {
                donorModel.addRow(new Object[]{d.getDonorId(), d.getFullName(), d.getBloodGroup(), d.getPhone(), d.getLocation(), d.getLastDonationDate(), d.isActive()});
            }

            stockModel.setRowCount(0);
            for (BloodUnit u : ctrl.getAllUnits()) {
                stockModel.addRow(new Object[]{u.getUnitId(), u.getUnitCode(), u.getDonorId(), u.getBloodGroup(), u.getComponent(), u.getExpiryDate(), u.getTestStatus(), u.getStockStatus()});
            }

            reqModel.setRowCount(0);
            for (BloodRequest r : ctrl.getAllRequests()){
                reqModel.addRow(new Object[]{r.getRequestId(), r.getHospitalName(), r.getPatientRef(), r.getBloodGroup(), r.getComponent(), r.getUnitsRequested(), r.getUrgency(), r.getStatus()});
            }

            if ("ADMIN".equals(ctrl.getCurrentUser().getRole())) {
                auditModel.setRowCount(0);
                for (String[] row : ctrl.getAuditLogs()) auditModel.addRow(row);
            }
        } catch (Exception ex) {
            showErr(ex);
        }
    }

    private JPanel wrapTwo(JComponent a, JComponent b) {
        JPanel p = new JPanel(new GridLayout(1, 2, 4, 0));
        p.add(a); p.add(b);
        return p;
    }

    private void showErr(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
