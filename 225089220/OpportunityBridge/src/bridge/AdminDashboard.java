package bridge;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import static bridge.App.*;

public class AdminDashboard extends JFrame {
    public AdminDashboard() {
        getContentPane().setPreferredSize(new Dimension(1114,672));
        getContentPane().setBackground(new Color(0xFBFAF8));
        initComponents();
        setLocationRelativeTo(null);
        bind(refresh, () -> { DB.setup(); load(); connected(dbStatus); });
        configure();
        attempt(() -> { load(); connected(dbStatus); },dbStatus);
    }

    private void configure(){
        adminNav(this,nav0,nav1,nav2,logout);
        bind(users,()->nav2.doClick());
        bind(create,()->{
            ManageOpportunitiesFrame f=new ManageOpportunitiesFrame();
            f.newEntry();go(this,f);
        });
    }
    private void load()throws Exception{
        String[] totals=DB.rows("SELECT (SELECT COUNT(*) FROM opportunities WHERE status='Published'),(SELECT COUNT(*) FROM opportunities WHERE status='Draft'),(SELECT COUNT(*) FROM users WHERE role='Student')").get(0);
        count0.setText("   "+totals[0]+"   Published");
        count1.setText("   "+totals[1]+"   Drafts");
        count2.setText("   "+totals[2]+"   Students");
        table(gridTable,new String[]{"Title","Category","Status"},DB.rows("SELECT title,category,status FROM opportunities ORDER BY id DESC LIMIT 7"),0,1,2);
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setDefaultCloseOperation(3);
        setTitle("Opportunity Bridge");
        setResizable(false);
        getContentPane().setLayout(null);
        heading = new javax.swing.JLabel();
        heading.setText("Admin Dashboard");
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

        nav0 = new javax.swing.JButton();
        nav0.setText("Dashboard");
        nav0.setFont(new java.awt.Font("Segoe UI", 1, 14));
        nav0.setBackground(new java.awt.Color(0x007F75));
        nav0.setForeground(new java.awt.Color(0xFFFFFF));
        nav0.setBorderPainted(false);
        nav0.setContentAreaFilled(false);
        nav0.setOpaque(true);
        getContentPane().add(nav0);
        nav0.setBounds(4, 194, 208, 56);

        nav1 = new javax.swing.JButton();
        nav1.setText("Manage Opportunities");
        nav1.setFont(new java.awt.Font("Segoe UI", 1, 14));
        nav1.setBackground(new java.awt.Color(0x002040));
        nav1.setForeground(new java.awt.Color(0xFFFFFF));
        nav1.setBorderPainted(false);
        nav1.setContentAreaFilled(false);
        nav1.setOpaque(true);
        getContentPane().add(nav1);
        nav1.setBounds(4, 256, 208, 56);

        nav2 = new javax.swing.JButton();
        nav2.setText("Manage Users");
        nav2.setFont(new java.awt.Font("Segoe UI", 1, 14));
        nav2.setBackground(new java.awt.Color(0x002040));
        nav2.setForeground(new java.awt.Color(0xFFFFFF));
        nav2.setBorderPainted(false);
        nav2.setContentAreaFilled(false);
        nav2.setOpaque(true);
        getContentPane().add(nav2);
        nav2.setBounds(4, 318, 208, 56);

        logout = new javax.swing.JButton();
        logout.setText("Log out");
        logout.setFont(new java.awt.Font("Segoe UI", 1, 16));
        logout.setBackground(new java.awt.Color(0x002040));
        logout.setForeground(new java.awt.Color(0xFFFFFF));
        logout.setBorderPainted(false);
        logout.setContentAreaFilled(false);
        logout.setOpaque(true);
        getContentPane().add(logout);
        logout.setBounds(4, 572, 208, 48);

        count0 = new javax.swing.JLabel();
        count0.setText("Published");
        count0.setFont(new java.awt.Font("Segoe UI", 1, 23));
        count0.setBackground(new java.awt.Color(0xDDF8EB));
        count0.setForeground(new java.awt.Color(0x10192F));
        count0.setOpaque(true);
        getContentPane().add(count0);
        count0.setBounds(238, 150, 273, 100);

        count1 = new javax.swing.JLabel();
        count1.setText("Drafts");
        count1.setFont(new java.awt.Font("Segoe UI", 1, 23));
        count1.setBackground(new java.awt.Color(0xDDEEFF));
        count1.setForeground(new java.awt.Color(0x10192F));
        count1.setOpaque(true);
        getContentPane().add(count1);
        count1.setBounds(528, 150, 273, 100);

        count2 = new javax.swing.JLabel();
        count2.setText("Students");
        count2.setFont(new java.awt.Font("Segoe UI", 1, 23));
        count2.setBackground(new java.awt.Color(0xEDE7FF));
        count2.setForeground(new java.awt.Color(0x10192F));
        count2.setOpaque(true);
        getContentPane().add(count2);
        count2.setBounds(818, 150, 273, 100);

        recent = new javax.swing.JLabel();
        recent.setText("Recent opportunities");
        recent.setFont(new java.awt.Font("Segoe UI", 1, 23));
        recent.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(recent);
        recent.setBounds(238, 278, 340, 48);

        create = new javax.swing.JButton();
        create.setText("+ Add opportunity");
        create.setFont(new java.awt.Font("Segoe UI", 1, 16));
        create.setBackground(new java.awt.Color(0x007F75));
        create.setForeground(new java.awt.Color(0xFFFFFF));
        create.setBorderPainted(false);
        create.setContentAreaFilled(false);
        create.setOpaque(true);
        getContentPane().add(create);
        create.setBounds(706, 279, 211, 42);

        users = new javax.swing.JButton();
        users.setText("Manage users");
        users.setFont(new java.awt.Font("Segoe UI", 1, 16));
        users.setBackground(new java.awt.Color(0x007F75));
        users.setForeground(new java.awt.Color(0xFFFFFF));
        users.setBorderPainted(false);
        users.setContentAreaFilled(false);
        users.setOpaque(true);
        getContentPane().add(users);
        users.setBounds(930, 279, 159, 42);

        grid = new javax.swing.JScrollPane();
        gridTable = new javax.swing.JTable();
        grid.setViewportView(gridTable);
        getContentPane().add(grid);
        grid.setBounds(238, 346, 852, 265);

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
    private javax.swing.JButton nav0;
    private javax.swing.JButton nav1;
    private javax.swing.JButton nav2;
    private javax.swing.JButton logout;
    private javax.swing.JLabel count0;
    private javax.swing.JLabel count1;
    private javax.swing.JLabel count2;
    private javax.swing.JLabel recent;
    private javax.swing.JButton create;
    private javax.swing.JButton users;
    private javax.swing.JScrollPane grid;
    private javax.swing.JTable gridTable;
    private javax.swing.JLabel brand;
    private javax.swing.JLabel brandEnd;
    private javax.swing.JPanel line;
    private javax.swing.JPanel rail;
    private javax.swing.JLabel dbStatus;
    private javax.swing.JButton refresh;
    // End of variables declaration//GEN-END:variables
}
