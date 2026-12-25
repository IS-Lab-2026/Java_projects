package bridge;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import static bridge.App.*;

public class WelcomeFrame extends JFrame {
    public WelcomeFrame() {
        getContentPane().setPreferredSize(new Dimension(1114,672));
        getContentPane().setBackground(new Color(0xFBFAF8));
        initComponents();
        setLocationRelativeTo(null);
        bind(refresh, () -> { DB.setup(); load(); connected(dbStatus); });
        configure();
        attempt(() -> { load(); connected(dbStatus); },dbStatus);
    }

    private void load() throws Exception {DB.setup();}
    private void configure(){
        bind(student,()->open("Student",false));
        bind(admin,()->open("Admin",false));
        bind(register,()->open("Student",true));
        bind(exit,this::dispose);
    }
    private void open(String role,boolean create){
        LoginFrame frame=new LoginFrame();
        frame.select(role,create);
        go(this,frame);
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setDefaultCloseOperation(3);
        setTitle("Opportunity Bridge");
        setResizable(false);
        getContentPane().setLayout(null);
        heading = new javax.swing.JLabel();
        heading.setText("Welcome!");
        heading.setFont(new java.awt.Font("Segoe UI", 1, 49));
        heading.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(heading);
        heading.setBounds(260, 22, 700, 77);

        intro = new javax.swing.JLabel();
        intro.setText("Choose a login option below or create a student account.");
        intro.setFont(new java.awt.Font("Segoe UI", 0, 20));
        intro.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(intro);
        intro.setBounds(260, 99, 828, 47);

        topic0 = new javax.swing.JLabel();
        topic0.setText("    Scholarships");
        topic0.setFont(new java.awt.Font("Segoe UI", 1, 20));
        topic0.setBackground(new java.awt.Color(0xD9F2EE));
        topic0.setForeground(new java.awt.Color(0x10192F));
        topic0.setOpaque(true);
        getContentPane().add(topic0);
        topic0.setBounds(254, 165, 400, 89);

        topic1 = new javax.swing.JLabel();
        topic1.setText("    Internships and jobs");
        topic1.setFont(new java.awt.Font("Segoe UI", 1, 20));
        topic1.setBackground(new java.awt.Color(0xDEEDFC));
        topic1.setForeground(new java.awt.Color(0x10192F));
        topic1.setOpaque(true);
        getContentPane().add(topic1);
        topic1.setBounds(679, 165, 400, 89);

        topic2 = new javax.swing.JLabel();
        topic2.setText("    Competitions and talent");
        topic2.setFont(new java.awt.Font("Segoe UI", 1, 20));
        topic2.setBackground(new java.awt.Color(0xEAE6FF));
        topic2.setForeground(new java.awt.Color(0x10192F));
        topic2.setOpaque(true);
        getContentPane().add(topic2);
        topic2.setBounds(254, 265, 400, 89);

        topic3 = new javax.swing.JLabel();
        topic3.setText("    Free learning resources");
        topic3.setFont(new java.awt.Font("Segoe UI", 1, 20));
        topic3.setBackground(new java.awt.Color(0xFFF0D5));
        topic3.setForeground(new java.awt.Color(0x10192F));
        topic3.setOpaque(true);
        getContentPane().add(topic3);
        topic3.setBounds(679, 265, 400, 89);

        headerPanel = new javax.swing.JPanel();
        headerPanel.setFont(new java.awt.Font("Segoe UI", 0, 16));
        headerPanel.setBackground(new java.awt.Color(0xD9F2EE));
        headerPanel.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(headerPanel);
        headerPanel.setBounds(216, 0, 898, 144);

        student = new javax.swing.JButton();
        student.setText("Student login");
        student.setFont(new java.awt.Font("Segoe UI", 1, 21));
        student.setBackground(new java.awt.Color(0x007F75));
        student.setForeground(new java.awt.Color(0xFFFFFF));
        student.setBorderPainted(false);
        student.setContentAreaFilled(false);
        student.setOpaque(true);
        getContentPane().add(student);
        student.setBounds(254, 415, 400, 72);

        admin = new javax.swing.JButton();
        admin.setText("Admin login");
        admin.setFont(new java.awt.Font("Segoe UI", 1, 21));
        admin.setBackground(new java.awt.Color(0xE8EFF4));
        admin.setForeground(new java.awt.Color(0x10192F));
        admin.setBorderPainted(false);
        admin.setContentAreaFilled(false);
        admin.setOpaque(true);
        getContentPane().add(admin);
        admin.setBounds(679, 415, 400, 72);

        register = new javax.swing.JButton();
        register.setText("Create student account");
        register.setFont(new java.awt.Font("Segoe UI", 1, 21));
        register.setBackground(new java.awt.Color(0xE8EFF4));
        register.setForeground(new java.awt.Color(0x10192F));
        register.setBorderPainted(false);
        register.setContentAreaFilled(false);
        register.setOpaque(true);
        getContentPane().add(register);
        register.setBounds(254, 509, 400, 72);

        exit = new javax.swing.JButton();
        exit.setText("Exit");
        exit.setFont(new java.awt.Font("Segoe UI", 1, 21));
        exit.setBackground(new java.awt.Color(0xE8EFF4));
        exit.setForeground(new java.awt.Color(0x10192F));
        exit.setBorderPainted(false);
        exit.setContentAreaFilled(false);
        exit.setOpaque(true);
        getContentPane().add(exit);
        exit.setBounds(679, 509, 400, 72);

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
    private javax.swing.JLabel intro;
    private javax.swing.JLabel topic0;
    private javax.swing.JLabel topic1;
    private javax.swing.JLabel topic2;
    private javax.swing.JLabel topic3;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JButton student;
    private javax.swing.JButton admin;
    private javax.swing.JButton register;
    private javax.swing.JButton exit;
    private javax.swing.JLabel brand;
    private javax.swing.JLabel brandEnd;
    private javax.swing.JPanel line;
    private javax.swing.JPanel rail;
    private javax.swing.JLabel dbStatus;
    private javax.swing.JButton refresh;
    // End of variables declaration//GEN-END:variables
}
