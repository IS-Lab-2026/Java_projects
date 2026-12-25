package bridge;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import static bridge.App.*;

public class ManageUsersFrame extends JFrame {
    public ManageUsersFrame() {
        getContentPane().setPreferredSize(new Dimension(1114,672));
        getContentPane().setBackground(new Color(0xFBFAF8));
        initComponents();
        setLocationRelativeTo(null);
        bind(refresh, () -> { DB.setup(); load(); connected(dbStatus); });
        configure();
        attempt(() -> { load(); connected(dbStatus); },dbStatus);
    }

    private List<String[]> data=List.of();
    private void configure(){
        adminNav(this,nav0,nav1,nav2,logout);
        watch(search,"Search name or email",this::load);
        bind(back,()->nav0.doClick());
        bind(create,()->editor(null));
        bind(edit,()->editor(selected()));
        gridTable.getSelectionModel().addListSelectionListener(e->{
            int i=gridTable.getSelectedRow();
            if(i>=0&&i<data.size())toggle.setText(data.get(i)[4].equals("Active")?"Deactivate":"Activate");
        });
        bind(toggle,()->{
            String[] r=selected();
            if(r[0].equals(uid))throw new Exception("You cannot deactivate your own account.");
            DB.exec("UPDATE users SET active=NOT active WHERE id=?",r[0]);load();
        });
    }
    private String[] selected()throws Exception{
        int i=gridTable.getSelectedRow();
        if(i<0)throw new Exception("Select a user first.");
        return data.get(i);
    }
    private void load()throws Exception{
        String q="%"+search.getText()+"%";
        data=DB.rows("SELECT id,full_name,email,role,IF(active,'Active','Inactive') FROM users WHERE full_name LIKE ? OR email LIKE ? ORDER BY id DESC",q,q);
        table(gridTable,new String[]{"Full name","Email","Role","Status"},data,1,2,3,4);
        gridTable.getColumnModel().getColumn(1).setPreferredWidth(200);
    }
    private void editor(String[] r)throws Exception{
        JTextField name=new JTextField(r==null?"":r[1],25),mail=new JTextField(r==null?"":r[2]);
        JComboBox<String> role=new JComboBox<>(new String[]{"Student","Admin"});
        if(r!=null){role.setSelectedItem(r[3]);role.setEnabled(!r[0].equals(uid));}
        JPasswordField pass=new JPasswordField();
        Object[] form={"Full name",name,"Email",mail,"Role",role,r==null?"Password":"New password (blank keeps current)",pass};
        if(JOptionPane.showConfirmDialog(this,form,r==null?"Add user":"Edit user",JOptionPane.OK_CANCEL_OPTION)!=0)return;
        String n=name.getText().trim(),m=mail.getText().trim(),p=new String(pass.getPassword());
        validateUser(n,m);
        if(r==null)DB.exec("INSERT INTO users(full_name,email,role,secret) VALUES(?,?,?,?)",n,m,role.getSelectedItem(),DB.hash(p));
        else DB.exec("UPDATE users SET full_name=?,email=?,role=?,secret=COALESCE(?,secret) WHERE id=?",n,m,role.getSelectedItem(),p.isEmpty()?null:DB.hash(p),r[0]);
        load();
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setDefaultCloseOperation(3);
        setTitle("Opportunity Bridge");
        setResizable(false);
        getContentPane().setLayout(null);
        heading = new javax.swing.JLabel();
        heading.setText("Manage Users");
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
        nav2.setBackground(new java.awt.Color(0x007F75));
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
        create.setText("+ Add user");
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
        grid.setBounds(238, 194, 854, 342);

        edit = new javax.swing.JButton();
        edit.setText("Edit user");
        edit.setFont(new java.awt.Font("Segoe UI", 1, 16));
        edit.setBackground(new java.awt.Color(0x007F75));
        edit.setForeground(new java.awt.Color(0xFFFFFF));
        edit.setBorderPainted(false);
        edit.setContentAreaFilled(false);
        edit.setOpaque(true);
        getContentPane().add(edit);
        edit.setBounds(534, 585, 196, 42);

        toggle = new javax.swing.JButton();
        toggle.setText("Deactivate");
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
