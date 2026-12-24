package beyond;

import javax.swing.*;
import static beyond.Main.*;
import static beyond.DatabaseConnection.*;

@SuppressWarnings({"unchecked","rawtypes"})
public class RequestFrame extends JFrame {
    public RequestFrame(User user,int id) {
        initComponents();
        getContentPane().setBackground(java.awt.Color.WHITE);
        getContentPane().setPreferredSize(new java.awt.Dimension(780,526));
        setPreferredSize(null);
        pack();
        setLocationRelativeTo(null);
        if(!user.role().equals("User")) throw new IllegalArgumentException();
        this.user=user;
        this.id=id;
        txtName.setText(user.name());
        txtDistrict.setText(user.district());
        cmbCategory.addItem("Education");
        cmbCategory.addItem("Justice and Protection");
        cmbCategory.addActionListener(e->choices());
        choices();
        if(id!=0) {
            lblHeader.setText("   Edit Request");
            btnSubmit.setText("Update");
            btnSubmit.setEnabled(false);
            attempt(this,this::loadRequest);
        }
    }

    private final User user;

    private final int id;
    private void choices() {
        cmbAssistance.setModel(new DefaultComboBoxModel(cmbCategory.getSelectedIndex()==0 ? Request.EDUCATION : Request.JUSTICE));
    }
    private void loadRequest() throws Exception {
        var m=Request.details(user,id);
        if(!"Pending".equals(m.getValueAt(0,5))) throw new Exception("Only pending requests can be edited.");
        cmbCategory.setSelectedItem(m.getValueAt(0,0));
        cmbAssistance.setSelectedItem(m.getValueAt(0,1));
        txtDistrict.setText(m.getValueAt(0,2).toString());
        txtAmount.setText(m.getValueAt(0,3).toString());
        areDescription.setText(m.getValueAt(0,4).toString());
        btnSubmit.setEnabled(true);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblHeader = new javax.swing.JLabel();
        lblName = new javax.swing.JLabel();
        txtName = new javax.swing.JTextField();
        lblCategory = new javax.swing.JLabel();
        cmbCategory = new javax.swing.JComboBox();
        lblAssistance = new javax.swing.JLabel();
        cmbAssistance = new javax.swing.JComboBox();
        lblDistrict = new javax.swing.JLabel();
        txtDistrict = new javax.swing.JTextField();
        lblAmount = new javax.swing.JLabel();
        txtAmount = new javax.swing.JTextField();
        lblDescription = new javax.swing.JLabel();
        areDescription = new javax.swing.JTextArea();
        scrollareDescription = new javax.swing.JScrollPane();
        btnSubmit = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        btnBack = new javax.swing.JButton();
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Beyond Class");
        setResizable(false);
        setPreferredSize(new java.awt.Dimension(796,565));
        getContentPane().setLayout(null);
        lblHeader.setText("   New Request");
        lblHeader.setBackground(new java.awt.Color(15, 40, 80));
        lblHeader.setForeground(new java.awt.Color(255, 255, 255));
        lblHeader.setOpaque(true);
        lblHeader.setFont(new java.awt.Font("Dialog", 1, 26));
        getContentPane().add(lblHeader);
        lblHeader.setBounds(0, 0, 780, 60);

        lblName.setText("Full Name:");
        lblName.setFont(new java.awt.Font("Dialog", 1, 16));
        getContentPane().add(lblName);
        lblName.setBounds(30, 83, 231, 36);

        txtName.setEditable(false);
        txtName.setFont(new java.awt.Font("Dialog", 0, 16));
        getContentPane().add(txtName);
        txtName.setBounds(265, 83, 485, 36);

        lblCategory.setText("Category:");
        lblCategory.setFont(new java.awt.Font("Dialog", 1, 16));
        getContentPane().add(lblCategory);
        lblCategory.setBounds(30, 130, 231, 36);

        cmbCategory.setFont(new java.awt.Font("Dialog", 0, 16));
        getContentPane().add(cmbCategory);
        cmbCategory.setBounds(265, 130, 485, 36);

        lblAssistance.setText("Assistance Required:");
        lblAssistance.setFont(new java.awt.Font("Dialog", 1, 16));
        getContentPane().add(lblAssistance);
        lblAssistance.setBounds(30, 177, 231, 36);

        cmbAssistance.setFont(new java.awt.Font("Dialog", 0, 16));
        getContentPane().add(cmbAssistance);
        cmbAssistance.setBounds(265, 177, 485, 36);

        lblDistrict.setText("District:");
        lblDistrict.setFont(new java.awt.Font("Dialog", 1, 16));
        getContentPane().add(lblDistrict);
        lblDistrict.setBounds(30, 224, 231, 36);

        txtDistrict.setFont(new java.awt.Font("Dialog", 0, 16));
        getContentPane().add(txtDistrict);
        txtDistrict.setBounds(265, 224, 485, 36);

        lblAmount.setText("Amount Needed (RWF):");
        lblAmount.setFont(new java.awt.Font("Dialog", 1, 16));
        getContentPane().add(lblAmount);
        lblAmount.setBounds(30, 271, 231, 36);

        txtAmount.setFont(new java.awt.Font("Dialog", 0, 16));
        getContentPane().add(txtAmount);
        txtAmount.setBounds(265, 271, 485, 36);

        lblDescription.setText("Description:");
        lblDescription.setFont(new java.awt.Font("Dialog", 1, 16));
        getContentPane().add(lblDescription);
        lblDescription.setBounds(30, 318, 231, 36);

        areDescription.setLineWrap(true);
        areDescription.setWrapStyleWord(true);
        areDescription.setFont(new java.awt.Font("Dialog", 0, 16));
        scrollareDescription.setViewportView(areDescription);
        getContentPane().add(scrollareDescription);
        scrollareDescription.setBounds(265, 318, 485, 108);

        btnSubmit.setText("Submit");
        btnSubmit.setBackground(new java.awt.Color(0, 128, 128));
        btnSubmit.setForeground(new java.awt.Color(255, 255, 255));
        btnSubmit.setOpaque(true);
        btnSubmit.setFocusPainted(false);
        btnSubmit.setFont(new java.awt.Font("Dialog", 1, 14));
        btnSubmit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSubmitActionPerformed(evt);
            }
        });
        getContentPane().add(btnSubmit);
        btnSubmit.setBounds(24, 453, 238, 44);

        btnClear.setText("Clear");
        btnClear.setBackground(new java.awt.Color(96, 104, 112));
        btnClear.setForeground(new java.awt.Color(255, 255, 255));
        btnClear.setOpaque(true);
        btnClear.setFocusPainted(false);
        btnClear.setFont(new java.awt.Font("Dialog", 1, 14));
        btnClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearActionPerformed(evt);
            }
        });
        getContentPane().add(btnClear);
        btnClear.setBounds(271, 453, 238, 44);

        btnBack.setText("Back");
        btnBack.setBackground(new java.awt.Color(96, 104, 112));
        btnBack.setForeground(new java.awt.Color(255, 255, 255));
        btnBack.setOpaque(true);
        btnBack.setFocusPainted(false);
        btnBack.setFont(new java.awt.Font("Dialog", 1, 14));
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });
        getContentPane().add(btnBack);
        btnBack.setBounds(518, 453, 238, 44);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSubmitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSubmitActionPerformed
        attempt(this, () -> {
            Request.save(user,id,cmbCategory.getSelectedItem().toString(),cmbAssistance.getSelectedItem().toString(),
                    required(txtDistrict.getText()),money(txtAmount.getText()),required(areDescription.getText()));
            open(this,new UserDashboard(user));
        });
    }//GEN-LAST:event_btnSubmitActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        attempt(this, () -> {
            cmbCategory.setSelectedIndex(0); txtDistrict.setText(""); txtAmount.setText(""); areDescription.setText("");
        });
    }//GEN-LAST:event_btnClearActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        attempt(this, () -> {
            open(this,new UserDashboard(user));
        });
    }//GEN-LAST:event_btnBackActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblName;
    private javax.swing.JTextField txtName;
    private javax.swing.JLabel lblCategory;
    private javax.swing.JComboBox cmbCategory;
    private javax.swing.JLabel lblAssistance;
    private javax.swing.JComboBox cmbAssistance;
    private javax.swing.JLabel lblDistrict;
    private javax.swing.JTextField txtDistrict;
    private javax.swing.JLabel lblAmount;
    private javax.swing.JTextField txtAmount;
    private javax.swing.JLabel lblDescription;
    private javax.swing.JTextArea areDescription;
    private javax.swing.JScrollPane scrollareDescription;
    private javax.swing.JButton btnSubmit;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnBack;
    // End of variables declaration//GEN-END:variables
}
