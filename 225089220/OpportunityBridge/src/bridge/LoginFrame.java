package bridge;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import static bridge.App.*;

public class LoginFrame extends JFrame {
    public LoginFrame() {
        getContentPane().setPreferredSize(new Dimension(1114,672));
        getContentPane().setBackground(new Color(0xFBFAF8));
        initComponents();
        setLocationRelativeTo(null);
        bind(refresh, () -> { DB.setup(); load(); connected(dbStatus); });
        configure();
        attempt(() -> { load(); connected(dbStatus); },dbStatus);
    }

    private void load()throws Exception{DB.rows("SELECT 1");}
    void select(String r,boolean create){
        role.setSelectedItem(r);
        SwingUtilities.invokeLater(()->(create?fullName:email).requestFocusInWindow());
    }
    private void configure(){
        role.addItem("Student");role.addItem("Admin");
        bind(back,()->logout(this));
        bind(showPass,()->{
            for(JPasswordField f:new JPasswordField[]{password,newPass,confirm})
                f.setEchoChar(showPass.isSelected()?(char)0:'●');
        });
        bind(login,()->{
            String r=role.getSelectedItem().toString();
            uid=DB.login(email.getText().trim(),new String(password.getPassword()),r);
            go(this,r.equals("Admin")?new AdminDashboard():new StudentDashboard());
        });
        password.addActionListener(e->login.doClick());
        bind(register,()->{
            String name=fullName.getText().trim(),mail=newEmail.getText().trim();
            validateUser(name,mail);
            String pass=new String(newPass.getPassword());
            if(!pass.equals(new String(confirm.getPassword())))throw new Exception("Passwords do not match.");
            DB.exec("INSERT INTO users(full_name,email,secret,role) VALUES(?,?,?,'Student')",name,mail,DB.hash(pass));
            role.setSelectedIndex(0);email.setText(mail);password.setText("");
            fullName.setText("");newEmail.setText("");newPass.setText("");confirm.setText("");
            JOptionPane.showMessageDialog(this,"Account created. Sign in with your password.");
        });
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setDefaultCloseOperation(3);
        setTitle("Opportunity Bridge");
        setResizable(false);
        getContentPane().setLayout(null);
        heading = new javax.swing.JLabel();
        heading.setText("Login and registration");
        heading.setFont(new java.awt.Font("Segoe UI", 1, 31));
        heading.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(heading);
        heading.setBounds(246, 10, 460, 110);

        headerPanel = new javax.swing.JPanel();
        headerPanel.setFont(new java.awt.Font("Segoe UI", 0, 16));
        headerPanel.setBackground(new java.awt.Color(0xD9F2EE));
        headerPanel.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(headerPanel);
        headerPanel.setBounds(216, 0, 898, 119);

        headerLine = new javax.swing.JPanel();
        headerLine.setFont(new java.awt.Font("Segoe UI", 0, 16));
        headerLine.setBackground(new java.awt.Color(0x007F75));
        headerLine.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(headerLine);
        headerLine.setBounds(216, 119, 898, 5);

        title0 = new javax.swing.JLabel();
        title0.setText("Sign in");
        title0.setFont(new java.awt.Font("Segoe UI", 1, 23));
        title0.setBackground(new java.awt.Color(0xD7F6EF));
        title0.setForeground(new java.awt.Color(0x10192F));
        title0.setOpaque(true);
        getContentPane().add(title0);
        title0.setBounds(246, 131, 400, 49);

        roleLabel = new javax.swing.JLabel();
        roleLabel.setText("Role");
        roleLabel.setFont(new java.awt.Font("Segoe UI", 1, 16));
        roleLabel.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(roleLabel);
        roleLabel.setBounds(246, 185, 380, 29);

        role = new javax.swing.JComboBox();
        role.setFont(new java.awt.Font("Segoe UI", 0, 16));
        role.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(role);
        role.setBounds(246, 215, 400, 39);

        emailLabel = new javax.swing.JLabel();
        emailLabel.setText("Email");
        emailLabel.setFont(new java.awt.Font("Segoe UI", 1, 16));
        emailLabel.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(emailLabel);
        emailLabel.setBounds(246, 261, 380, 29);

        email = new javax.swing.JTextField();
        email.setFont(new java.awt.Font("Segoe UI", 0, 16));
        email.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(email);
        email.setBounds(246, 291, 400, 39);

        passwordLabel = new javax.swing.JLabel();
        passwordLabel.setText("Password");
        passwordLabel.setFont(new java.awt.Font("Segoe UI", 1, 16));
        passwordLabel.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(passwordLabel);
        passwordLabel.setBounds(246, 337, 380, 29);

        password = new javax.swing.JPasswordField();
        password.setFont(new java.awt.Font("Segoe UI", 0, 16));
        password.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(password);
        password.setBounds(246, 367, 400, 39);

        login = new javax.swing.JButton();
        login.setText("Sign in");
        login.setFont(new java.awt.Font("Segoe UI", 1, 16));
        login.setBackground(new java.awt.Color(0x007F75));
        login.setForeground(new java.awt.Color(0xFFFFFF));
        login.setBorderPainted(false);
        login.setContentAreaFilled(false);
        login.setOpaque(true);
        getContentPane().add(login);
        login.setBounds(246, 500, 400, 47);

        title1 = new javax.swing.JLabel();
        title1.setText("Create student account");
        title1.setFont(new java.awt.Font("Segoe UI", 1, 23));
        title1.setBackground(new java.awt.Color(0xEDEAFF));
        title1.setForeground(new java.awt.Color(0x10192F));
        title1.setOpaque(true);
        getContentPane().add(title1);
        title1.setBounds(681, 131, 400, 49);

        fullNameLabel = new javax.swing.JLabel();
        fullNameLabel.setText("Full name");
        fullNameLabel.setFont(new java.awt.Font("Segoe UI", 1, 16));
        fullNameLabel.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(fullNameLabel);
        fullNameLabel.setBounds(681, 185, 380, 29);

        fullName = new javax.swing.JTextField();
        fullName.setFont(new java.awt.Font("Segoe UI", 0, 16));
        fullName.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(fullName);
        fullName.setBounds(681, 215, 400, 39);

        newEmailLabel = new javax.swing.JLabel();
        newEmailLabel.setText("Email");
        newEmailLabel.setFont(new java.awt.Font("Segoe UI", 1, 16));
        newEmailLabel.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(newEmailLabel);
        newEmailLabel.setBounds(681, 261, 380, 29);

        newEmail = new javax.swing.JTextField();
        newEmail.setFont(new java.awt.Font("Segoe UI", 0, 16));
        newEmail.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(newEmail);
        newEmail.setBounds(681, 291, 400, 39);

        newPassLabel = new javax.swing.JLabel();
        newPassLabel.setText("Password");
        newPassLabel.setFont(new java.awt.Font("Segoe UI", 1, 16));
        newPassLabel.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(newPassLabel);
        newPassLabel.setBounds(681, 337, 380, 29);

        newPass = new javax.swing.JPasswordField();
        newPass.setFont(new java.awt.Font("Segoe UI", 0, 16));
        newPass.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(newPass);
        newPass.setBounds(681, 367, 400, 39);

        confirmLabel = new javax.swing.JLabel();
        confirmLabel.setText("Confirm password");
        confirmLabel.setFont(new java.awt.Font("Segoe UI", 1, 16));
        confirmLabel.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(confirmLabel);
        confirmLabel.setBounds(681, 413, 380, 29);

        confirm = new javax.swing.JPasswordField();
        confirm.setFont(new java.awt.Font("Segoe UI", 0, 16));
        confirm.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(confirm);
        confirm.setBounds(681, 443, 400, 39);

        register = new javax.swing.JButton();
        register.setText("Register");
        register.setFont(new java.awt.Font("Segoe UI", 1, 16));
        register.setBackground(new java.awt.Color(0x007F75));
        register.setForeground(new java.awt.Color(0xFFFFFF));
        register.setBorderPainted(false);
        register.setContentAreaFilled(false);
        register.setOpaque(true);
        getContentPane().add(register);
        register.setBounds(681, 500, 400, 47);

        showPass = new javax.swing.JCheckBox();
        showPass.setText("Show passwords");
        showPass.setFont(new java.awt.Font("Segoe UI", 0, 16));
        showPass.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(showPass);
        showPass.setBounds(246, 426, 300, 40);

        back = new javax.swing.JButton();
        back.setText("Back");
        back.setFont(new java.awt.Font("Segoe UI", 1, 16));
        back.setBackground(new java.awt.Color(0xE3EBEF));
        back.setForeground(new java.awt.Color(0x10192F));
        back.setBorderPainted(false);
        back.setContentAreaFilled(false);
        back.setOpaque(true);
        getContentPane().add(back);
        back.setBounds(246, 572, 130, 42);

        brand = new javax.swing.JLabel();
        brand.setText("Opportunity");
        brand.setFont(new java.awt.Font("Segoe UI", 1, 26));
        brand.setForeground(new java.awt.Color(0xFFFFFF));
        getContentPane().add(brand);
        brand.setBounds(16, 36, 195, 42);

        brandEnd = new javax.swing.JLabel();
        brandEnd.setText("Bridge");
        brandEnd.setFont(new java.awt.Font("Segoe UI", 1, 26));
        brandEnd.setForeground(new java.awt.Color(0x82E9D5));
        getContentPane().add(brandEnd);
        brandEnd.setBounds(16, 78, 190, 42);

        line = new javax.swing.JPanel();
        line.setFont(new java.awt.Font("Segoe UI", 0, 16));
        line.setBackground(new java.awt.Color(0x007F75));
        line.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(line);
        line.setBounds(16, 148, 180, 4);

        rail = new javax.swing.JPanel();
        rail.setFont(new java.awt.Font("Segoe UI", 0, 16));
        rail.setBackground(new java.awt.Color(0x002040));
        rail.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(rail);
        rail.setBounds(0, 0, 216, 636);

        dbStatus = new javax.swing.JLabel();
        dbStatus.setText("Checking database...");
        dbStatus.setFont(new java.awt.Font("Segoe UI", 1, 13));
        dbStatus.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(dbStatus);
        dbStatus.setBounds(14, 640, 895, 28);

        refresh = new javax.swing.JButton();
        refresh.setText("Refresh");
        refresh.setFont(new java.awt.Font("Segoe UI", 1, 14));
        refresh.setBackground(new java.awt.Color(0x007F75));
        refresh.setForeground(new java.awt.Color(0xFFFFFF));
        refresh.setBorderPainted(false);
        refresh.setContentAreaFilled(false);
        refresh.setOpaque(true);
        getContentPane().add(refresh);
        refresh.setBounds(982, 639, 116, 30);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel heading;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JPanel headerLine;
    private javax.swing.JLabel title0;
    private javax.swing.JLabel roleLabel;
    private javax.swing.JComboBox role;
    private javax.swing.JLabel emailLabel;
    private javax.swing.JTextField email;
    private javax.swing.JLabel passwordLabel;
    private javax.swing.JPasswordField password;
    private javax.swing.JButton login;
    private javax.swing.JLabel title1;
    private javax.swing.JLabel fullNameLabel;
    private javax.swing.JTextField fullName;
    private javax.swing.JLabel newEmailLabel;
    private javax.swing.JTextField newEmail;
    private javax.swing.JLabel newPassLabel;
    private javax.swing.JPasswordField newPass;
    private javax.swing.JLabel confirmLabel;
    private javax.swing.JPasswordField confirm;
    private javax.swing.JButton register;
    private javax.swing.JCheckBox showPass;
    private javax.swing.JButton back;
    private javax.swing.JLabel brand;
    private javax.swing.JLabel brandEnd;
    private javax.swing.JPanel line;
    private javax.swing.JPanel rail;
    private javax.swing.JLabel dbStatus;
    private javax.swing.JButton refresh;
    // End of variables declaration//GEN-END:variables
}
