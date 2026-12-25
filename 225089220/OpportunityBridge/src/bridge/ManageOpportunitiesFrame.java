package bridge;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import static bridge.App.*;

public class ManageOpportunitiesFrame extends JFrame {
    public ManageOpportunitiesFrame() {
        getContentPane().setPreferredSize(new Dimension(1114,672));
        getContentPane().setBackground(new Color(0xFBFAF8));
        initComponents();
        setLocationRelativeTo(null);
        bind(refresh, () -> { DB.setup(); load(); connected(dbStatus); });
        configure();
        attempt(() -> { load(); connected(dbStatus); },dbStatus);
    }

    private List<String[]> data=List.of();
    private String id;
    private void configure(){
        adminNav(this,nav0,nav1,nav2,logout);
        for(String s:DB.categories)category.addItem(s);
        for(String s:new String[]{"Draft","Published","Archived"})status.addItem(s);
        deadline.setToolTipText("YYYY-MM-DD or blank");
        gridTable.getSelectionModel().addListSelectionListener(e->{
            int i=gridTable.getSelectedRow();
            if(i>=0 && i<data.size())fill(data.get(i));
        });
        watch(search,"Search opportunities",this::load);
        bind(create,this::newEntry);
        bind(back,()->nav0.doClick());
        bind(edit,this::saveRecord);
        bind(toggle,()->{
            if(id==null)return;
            DB.exec("UPDATE opportunities SET status='Archived' WHERE id=?",id);load();
        });
    }
    void newEntry(){
        gridTable.clearSelection();
        fill(new String[]{null,"","Scholarship","","","","","","","","Draft"});
        titleField.requestFocusInWindow();
    }
    private void fill(String[] r){
        id=r[0];titleField.setText(r[1]);category.setSelectedItem(r[2]);funding.setText(r[3]);
        level.setText(r[4]);location.setText(r[5]);deadline.setText(r[6]);eligibility.setText(r[7]);
        instructions.setText(r[8]);link.setText(r[9]);status.setSelectedItem(r[10]);
        edit.setText(id==null?"Save new listing":"Save changes");
        toggle.setEnabled(id!=null&&!r[10].equals("Archived"));
    }
    private void load()throws Exception{
        data=DB.rows("SELECT * FROM opportunities WHERE title LIKE ? ORDER BY id DESC","%"+search.getText()+"%");
        table(gridTable,new String[]{"Title","Category","Deadline","Status"},data,1,2,6,10);
        if(data.isEmpty())newEntry();
    }
    private void saveRecord()throws Exception{
        String title=titleField.getText().trim(),date=deadline.getText().trim(),url=link.getText().trim();
        if(title.isEmpty())throw new Exception("Enter a title.");
        if(!url.isEmpty()&&(!url.startsWith("https://")||java.net.URI.create(url).getHost()==null))throw new Exception("Use an https:// link.");
        Object[] values={title,category.getSelectedItem(),funding.getText(),level.getText(),location.getText(),
            date.isEmpty()?null:java.sql.Date.valueOf(java.time.LocalDate.parse(date)),eligibility.getText(),instructions.getText(),url,status.getSelectedItem()};
        String fields="title=?,category=?,funding=?,level=?,location=?,deadline=?,eligibility=?,steps=?,link=?,status=?";
        if(id==null)DB.exec("INSERT INTO opportunities SET "+fields,values);
        else{
            Object[] args=java.util.Arrays.copyOf(values,11);args[10]=id;
            DB.exec("UPDATE opportunities SET "+fields+" WHERE id=?",args);
        }
        search.setText("");load();
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setDefaultCloseOperation(3);
        setTitle("Opportunity Bridge");
        setResizable(false);
        getContentPane().setLayout(null);
        heading = new javax.swing.JLabel();
        heading.setText("Manage Opportunities");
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
        nav0.setBackground(new java.awt.Color(0x002040));
        nav0.setForeground(new java.awt.Color(0xFFFFFF));
        nav0.setBorderPainted(false);
        nav0.setContentAreaFilled(false);
        nav0.setOpaque(true);
        getContentPane().add(nav0);
        nav0.setBounds(4, 194, 208, 56);

        nav1 = new javax.swing.JButton();
        nav1.setText("Manage Opportunities");
        nav1.setFont(new java.awt.Font("Segoe UI", 1, 14));
        nav1.setBackground(new java.awt.Color(0x007F75));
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

        search = new javax.swing.JTextField();
        search.setFont(new java.awt.Font("Segoe UI", 0, 16));
        search.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(search);
        search.setBounds(323, 139, 538, 43);

        searchLabel = new javax.swing.JLabel();
        searchLabel.setText("Search");
        searchLabel.setFont(new java.awt.Font("Segoe UI", 1, 16));
        searchLabel.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(searchLabel);
        searchLabel.setBounds(240, 142, 81, 34);

        create = new javax.swing.JButton();
        create.setText("+ Add opportunity");
        create.setFont(new java.awt.Font("Segoe UI", 1, 16));
        create.setBackground(new java.awt.Color(0x007F75));
        create.setForeground(new java.awt.Color(0xFFFFFF));
        create.setBorderPainted(false);
        create.setContentAreaFilled(false);
        create.setOpaque(true);
        getContentPane().add(create);
        create.setBounds(875, 139, 217, 43);

        grid = new javax.swing.JScrollPane();
        gridTable = new javax.swing.JTable();
        grid.setViewportView(gridTable);
        getContentPane().add(grid);
        grid.setBounds(238, 194, 854, 162);

        titleFieldLabel = new javax.swing.JLabel();
        titleFieldLabel.setText("Title");
        titleFieldLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        titleFieldLabel.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(titleFieldLabel);
        titleFieldLabel.setBounds(237, 367, 103, 34);

        titleField = new javax.swing.JTextField();
        titleField.setFont(new java.awt.Font("Segoe UI", 0, 14));
        titleField.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(titleField);
        titleField.setBounds(339, 367, 320, 34);

        categoryLabel = new javax.swing.JLabel();
        categoryLabel.setText("Category");
        categoryLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        categoryLabel.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(categoryLabel);
        categoryLabel.setBounds(669, 367, 103, 34);

        category = new javax.swing.JComboBox();
        category.setFont(new java.awt.Font("Segoe UI", 0, 14));
        category.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(category);
        category.setBounds(771, 367, 320, 34);

        statusLabel = new javax.swing.JLabel();
        statusLabel.setText("Status");
        statusLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        statusLabel.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(statusLabel);
        statusLabel.setBounds(237, 409, 103, 34);

        status = new javax.swing.JComboBox();
        status.setFont(new java.awt.Font("Segoe UI", 0, 14));
        status.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(status);
        status.setBounds(339, 409, 320, 34);

        fundingLabel = new javax.swing.JLabel();
        fundingLabel.setText("Funding");
        fundingLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        fundingLabel.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(fundingLabel);
        fundingLabel.setBounds(669, 409, 103, 34);

        funding = new javax.swing.JTextField();
        funding.setFont(new java.awt.Font("Segoe UI", 0, 14));
        funding.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(funding);
        funding.setBounds(771, 409, 320, 34);

        levelLabel = new javax.swing.JLabel();
        levelLabel.setText("Study level");
        levelLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        levelLabel.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(levelLabel);
        levelLabel.setBounds(237, 451, 103, 34);

        level = new javax.swing.JTextField();
        level.setFont(new java.awt.Font("Segoe UI", 0, 14));
        level.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(level);
        level.setBounds(339, 451, 320, 34);

        locationLabel = new javax.swing.JLabel();
        locationLabel.setText("Location");
        locationLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        locationLabel.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(locationLabel);
        locationLabel.setBounds(669, 451, 103, 34);

        location = new javax.swing.JTextField();
        location.setFont(new java.awt.Font("Segoe UI", 0, 14));
        location.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(location);
        location.setBounds(771, 451, 320, 34);

        deadlineLabel = new javax.swing.JLabel();
        deadlineLabel.setText("Deadline");
        deadlineLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        deadlineLabel.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(deadlineLabel);
        deadlineLabel.setBounds(237, 493, 103, 34);

        deadline = new javax.swing.JTextField();
        deadline.setFont(new java.awt.Font("Segoe UI", 0, 14));
        deadline.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(deadline);
        deadline.setBounds(339, 493, 320, 34);

        linkLabel = new javax.swing.JLabel();
        linkLabel.setText("Link");
        linkLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        linkLabel.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(linkLabel);
        linkLabel.setBounds(669, 493, 103, 34);

        link = new javax.swing.JTextField();
        link.setFont(new java.awt.Font("Segoe UI", 0, 14));
        link.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(link);
        link.setBounds(771, 493, 320, 34);

        eligibilityLabel = new javax.swing.JLabel();
        eligibilityLabel.setText("Eligibility");
        eligibilityLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        eligibilityLabel.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(eligibilityLabel);
        eligibilityLabel.setBounds(237, 535, 103, 34);

        eligibility = new javax.swing.JTextField();
        eligibility.setFont(new java.awt.Font("Segoe UI", 0, 14));
        eligibility.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(eligibility);
        eligibility.setBounds(339, 535, 320, 34);

        instructionsLabel = new javax.swing.JLabel();
        instructionsLabel.setText("Steps");
        instructionsLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        instructionsLabel.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(instructionsLabel);
        instructionsLabel.setBounds(669, 535, 103, 34);

        instructions = new javax.swing.JTextField();
        instructions.setFont(new java.awt.Font("Segoe UI", 0, 14));
        instructions.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(instructions);
        instructions.setBounds(771, 535, 320, 34);

        edit = new javax.swing.JButton();
        edit.setText("Save changes");
        edit.setFont(new java.awt.Font("Segoe UI", 1, 16));
        edit.setBackground(new java.awt.Color(0x007F75));
        edit.setForeground(new java.awt.Color(0xFFFFFF));
        edit.setBorderPainted(false);
        edit.setContentAreaFilled(false);
        edit.setOpaque(true);
        getContentPane().add(edit);
        edit.setBounds(534, 585, 196, 42);

        toggle = new javax.swing.JButton();
        toggle.setText("Archive");
        toggle.setFont(new java.awt.Font("Segoe UI", 1, 16));
        toggle.setBackground(new java.awt.Color(0xFCE6DE));
        toggle.setForeground(new java.awt.Color(0x10192F));
        toggle.setBorderPainted(false);
        toggle.setContentAreaFilled(false);
        toggle.setOpaque(true);
        getContentPane().add(toggle);
        toggle.setBounds(745, 585, 180, 42);

        back = new javax.swing.JButton();
        back.setText("Back");
        back.setFont(new java.awt.Font("Segoe UI", 1, 16));
        back.setBackground(new java.awt.Color(0xE5EDF2));
        back.setForeground(new java.awt.Color(0x10192F));
        back.setBorderPainted(false);
        back.setContentAreaFilled(false);
        back.setOpaque(true);
        getContentPane().add(back);
        back.setBounds(945, 585, 143, 42);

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
    private javax.swing.JTextField search;
    private javax.swing.JLabel searchLabel;
    private javax.swing.JButton create;
    private javax.swing.JScrollPane grid;
    private javax.swing.JTable gridTable;
    private javax.swing.JLabel titleFieldLabel;
    private javax.swing.JTextField titleField;
    private javax.swing.JLabel categoryLabel;
    private javax.swing.JComboBox category;
    private javax.swing.JLabel statusLabel;
    private javax.swing.JComboBox status;
    private javax.swing.JLabel fundingLabel;
    private javax.swing.JTextField funding;
    private javax.swing.JLabel levelLabel;
    private javax.swing.JTextField level;
    private javax.swing.JLabel locationLabel;
    private javax.swing.JTextField location;
    private javax.swing.JLabel deadlineLabel;
    private javax.swing.JTextField deadline;
    private javax.swing.JLabel linkLabel;
    private javax.swing.JTextField link;
    private javax.swing.JLabel eligibilityLabel;
    private javax.swing.JTextField eligibility;
    private javax.swing.JLabel instructionsLabel;
    private javax.swing.JTextField instructions;
    private javax.swing.JButton edit;
    private javax.swing.JButton toggle;
    private javax.swing.JButton back;
    private javax.swing.JLabel brand;
    private javax.swing.JLabel brandEnd;
    private javax.swing.JPanel line;
    private javax.swing.JPanel rail;
    private javax.swing.JLabel dbStatus;
    private javax.swing.JButton refresh;
    // End of variables declaration//GEN-END:variables
}
