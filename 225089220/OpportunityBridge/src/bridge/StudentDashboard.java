package bridge;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import static bridge.App.*;

public class StudentDashboard extends JFrame {
    public StudentDashboard() {
        getContentPane().setPreferredSize(new Dimension(1114,672));
        getContentPane().setBackground(new Color(0xFBFAF8));
        initComponents();
        setLocationRelativeTo(null);
        bind(refresh, () -> { DB.setup(); load(); connected(dbStatus); });
        configure();
        attempt(() -> { load(); connected(dbStatus); },dbStatus);
    }

    private int tab,offset,selected;
    private boolean openOnly;
    private String area="",fund="";
    private List<String[]> records=List.of();
    private JButton[] tabs,items;
    private int group(String category){
        int i=java.util.Arrays.asList(DB.categories).indexOf(category);
        return i==0?1:i<=4?2:i<=8?3:4;
    }
    private void configure(){
        tabs=new JButton[]{tab0,tab1,tab2,tab3,tab4,tab5};
        items=new JButton[]{item0,item1,item2,item3};
        for(JButton button:tabs){button.setHorizontalAlignment(SwingConstants.LEFT);button.setMargin(new Insets(3,7,3,3));}
        detailsTable.setEditable(false);detailsTable.setLineWrap(true);detailsTable.setWrapStyleWord(true);
        detailsTable.setFont(new Font("Segoe UI",0,16));
        for(int i=0;i<tabs.length;i++){
            int j=i;
            bind(tabs[i],()->{tab=j;offset=0;load();});
        }
        for(int i=0;i<items.length;i++){
            int j=i;
            items[i].setHorizontalAlignment(SwingConstants.LEFT);
            bind(items[i],()->display(j));
        }
        watch(search,"Search opportunities",()->{offset=0;load();});
        bind(prev,()->{offset-=4;display(0);});
        bind(next,()->{offset+=4;display(0);});
        bind(logout,()->logout(this));
        bind(save,()->{
            String[] r=records.get(offset+selected);
            DB.exec(r[11].equals("0")?"INSERT IGNORE INTO saved(uid,oid) VALUES(?,?)":"DELETE FROM saved WHERE uid=? AND oid=?",uid,r[0]);
            int old=selected;load();
            if(offset+old<records.size())display(old);
        });
        bind(filters,()->{
            JTextField place=new JTextField(area,20),money=new JTextField(fund);
            JCheckBox open=new JCheckBox("Hide expired listings",openOnly);
            Object[] controls={"Location",place,"Funding",money,open};
            int choice=JOptionPane.showOptionDialog(this,controls,"Filters",0,-1,null,new String[]{"Apply","Reset","Cancel"},"Apply");
            if(choice==0||choice==1){
                area=choice==0?place.getText().trim():"";fund=choice==0?money.getText().trim():"";
                openOnly=choice==0&&open.isSelected();offset=0;load();
            }
        });
        bind(steps,()->{
            String[] r=records.get(offset+selected);
            JTextArea text=new JTextArea(r[7]+"\n\n"+r[8]+"\n\n"+r[9],10,38);
            text.setWrapStyleWord(true);text.setLineWrap(true);text.setEditable(false);
            Object[] options=r[9].isBlank()?new String[]{"Close"}:new String[]{"Open link","Close"};
            if(JOptionPane.showOptionDialog(this,new JScrollPane(text),r[1],0,-1,null,options,options[0])==0&&r[9].startsWith("https://"))
                Desktop.getDesktop().browse(java.net.URI.create(r[9]));
        });
    }
    private void load()throws Exception{
        String q="%"+search.getText().trim()+"%";
        records=DB.rows("SELECT o.*,IF(s.uid IS NULL,0,1) FROM opportunities o LEFT JOIN saved s ON o.id=s.oid AND s.uid=? WHERE o.status='Published' AND (o.title LIKE ? OR o.category LIKE ?) AND o.location LIKE ? AND o.funding LIKE ? "+
            (openOnly?" AND (deadline IS NULL OR deadline>=CURRENT_DATE) ":"")+" ORDER BY o.id",uid,q,q,"%"+area+"%","%"+fund+"%")
            .stream().filter(r->tab==0||tab==group(r[2])||tab==5&&r[11].equals("1")).toList();
        if(offset>=records.size())offset=0;
        display(0);
    }
    private void display(int index){
        selected=index;
        for(int i=0;i<tabs.length;i++)tabs[i].setBackground(tab==i?TEAL:NAVY);
        for(int i=0;i<4;i++){
            JButton b=items[i];
            b.setVisible(offset+i<records.size());
            if(b.isVisible()){
                String[] r=records.get(offset+i);
                b.setText("<html><b>"+html(r[1])+"</b><br>"+html(r[2])+"</html>");
                b.setBackground(index==i?new Color(0xD6F7ED):Color.WHITE);
            }
        }
        prev.setEnabled(offset>0);next.setEnabled(offset+4<records.size());
        page.setText(records.isEmpty()?"No results":(offset+1)+"–"+Math.min(offset+4,records.size())+" of "+records.size());
        boolean found=!records.isEmpty();
        save.setEnabled(found);steps.setEnabled(found);
        String[] r=found?records.get(offset+index):new String[]{"","No matches","","","","","","Try another category or reset filters.","","","","0"};
        titleLabel.setText(r[1]);titleLabel.setToolTipText(r[1]);
        save.setText(r[11].equals("1")?"Unsave":"Save");
        funding.setText("  "+r[3]);value0.setText(r[4]);value1.setText(r[5]);
        value2.setText(r[6].isEmpty()?(found?"Ongoing":""):java.time.LocalDate.parse(r[6]).format(java.time.format.DateTimeFormatter.ofPattern("d MMMM yyyy",java.util.Locale.ENGLISH)));
        detailsTable.setText(r[7]);detailsTable.setCaretPosition(0);
        steps.setText(group(r[2])==4?"View learning resource":"View application steps");
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setDefaultCloseOperation(3);
        setTitle("Opportunity Bridge");
        setResizable(false);
        getContentPane().setLayout(null);
        heading = new javax.swing.JLabel();
        heading.setText("Student Dashboard");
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

        tab0 = new javax.swing.JButton();
        tab0.setText("Explore");
        tab0.setFont(new java.awt.Font("Segoe UI", 1, 14));
        tab0.setBackground(new java.awt.Color(0x002040));
        tab0.setForeground(new java.awt.Color(0xFFFFFF));
        tab0.setBorderPainted(false);
        tab0.setContentAreaFilled(false);
        tab0.setOpaque(true);
        getContentPane().add(tab0);
        tab0.setBounds(5, 183, 206, 51);

        tab1 = new javax.swing.JButton();
        tab1.setText("Scholarships");
        tab1.setFont(new java.awt.Font("Segoe UI", 1, 14));
        tab1.setBackground(new java.awt.Color(0x002040));
        tab1.setForeground(new java.awt.Color(0xFFFFFF));
        tab1.setBorderPainted(false);
        tab1.setContentAreaFilled(false);
        tab1.setOpaque(true);
        getContentPane().add(tab1);
        tab1.setBounds(5, 239, 206, 51);

        tab2 = new javax.swing.JButton();
        tab2.setText("Internships & Jobs");
        tab2.setFont(new java.awt.Font("Segoe UI", 1, 14));
        tab2.setBackground(new java.awt.Color(0x002040));
        tab2.setForeground(new java.awt.Color(0xFFFFFF));
        tab2.setBorderPainted(false);
        tab2.setContentAreaFilled(false);
        tab2.setOpaque(true);
        getContentPane().add(tab2);
        tab2.setBounds(5, 295, 206, 51);

        tab3 = new javax.swing.JButton();
        tab3.setText("Competitions & Talent");
        tab3.setFont(new java.awt.Font("Segoe UI", 1, 14));
        tab3.setBackground(new java.awt.Color(0x002040));
        tab3.setForeground(new java.awt.Color(0xFFFFFF));
        tab3.setBorderPainted(false);
        tab3.setContentAreaFilled(false);
        tab3.setOpaque(true);
        getContentPane().add(tab3);
        tab3.setBounds(5, 351, 206, 51);

        tab4 = new javax.swing.JButton();
        tab4.setText("Free Learning");
        tab4.setFont(new java.awt.Font("Segoe UI", 1, 14));
        tab4.setBackground(new java.awt.Color(0x002040));
        tab4.setForeground(new java.awt.Color(0xFFFFFF));
        tab4.setBorderPainted(false);
        tab4.setContentAreaFilled(false);
        tab4.setOpaque(true);
        getContentPane().add(tab4);
        tab4.setBounds(5, 407, 206, 51);

        tab5 = new javax.swing.JButton();
        tab5.setText("Saved");
        tab5.setFont(new java.awt.Font("Segoe UI", 1, 14));
        tab5.setBackground(new java.awt.Color(0x002040));
        tab5.setForeground(new java.awt.Color(0xFFFFFF));
        tab5.setBorderPainted(false);
        tab5.setContentAreaFilled(false);
        tab5.setOpaque(true);
        getContentPane().add(tab5);
        tab5.setBounds(5, 463, 206, 51);

        logout = new javax.swing.JButton();
        logout.setText("Log out");
        logout.setFont(new java.awt.Font("Segoe UI", 1, 16));
        logout.setBackground(new java.awt.Color(0x002040));
        logout.setForeground(new java.awt.Color(0xFFFFFF));
        logout.setBorderPainted(false);
        logout.setContentAreaFilled(false);
        logout.setOpaque(true);
        getContentPane().add(logout);
        logout.setBounds(5, 570, 206, 49);

        search = new javax.swing.JTextField();
        search.setFont(new java.awt.Font("Segoe UI", 0, 16));
        search.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(search);
        search.setBounds(327, 134, 628, 45);

        searchLabel = new javax.swing.JLabel();
        searchLabel.setText("Search");
        searchLabel.setFont(new java.awt.Font("Segoe UI", 1, 16));
        searchLabel.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(searchLabel);
        searchLabel.setBounds(239, 137, 85, 34);

        filters = new javax.swing.JButton();
        filters.setText("Filters");
        filters.setFont(new java.awt.Font("Segoe UI", 1, 16));
        filters.setBackground(new java.awt.Color(0x007F75));
        filters.setForeground(new java.awt.Color(0xFFFFFF));
        filters.setBorderPainted(false);
        filters.setContentAreaFilled(false);
        filters.setOpaque(true);
        getContentPane().add(filters);
        filters.setBounds(967, 134, 131, 45);

        item0 = new javax.swing.JButton();
        item0.setFont(new java.awt.Font("Segoe UI", 1, 15));
        item0.setBackground(new java.awt.Color(0xFFFFFF));
        item0.setForeground(new java.awt.Color(0x10192F));
        item0.setBorderPainted(false);
        item0.setContentAreaFilled(false);
        item0.setOpaque(true);
        getContentPane().add(item0);
        item0.setBounds(235, 195, 402, 84);

        item1 = new javax.swing.JButton();
        item1.setFont(new java.awt.Font("Segoe UI", 1, 15));
        item1.setBackground(new java.awt.Color(0xFFFFFF));
        item1.setForeground(new java.awt.Color(0x10192F));
        item1.setBorderPainted(false);
        item1.setContentAreaFilled(false);
        item1.setOpaque(true);
        getContentPane().add(item1);
        item1.setBounds(235, 289, 402, 84);

        item2 = new javax.swing.JButton();
        item2.setFont(new java.awt.Font("Segoe UI", 1, 15));
        item2.setBackground(new java.awt.Color(0xFFFFFF));
        item2.setForeground(new java.awt.Color(0x10192F));
        item2.setBorderPainted(false);
        item2.setContentAreaFilled(false);
        item2.setOpaque(true);
        getContentPane().add(item2);
        item2.setBounds(235, 383, 402, 84);

        item3 = new javax.swing.JButton();
        item3.setFont(new java.awt.Font("Segoe UI", 1, 15));
        item3.setBackground(new java.awt.Color(0xFFFFFF));
        item3.setForeground(new java.awt.Color(0x10192F));
        item3.setBorderPainted(false);
        item3.setContentAreaFilled(false);
        item3.setOpaque(true);
        getContentPane().add(item3);
        item3.setBounds(235, 477, 402, 84);

        prev = new javax.swing.JButton();
        prev.setText("Previous");
        prev.setFont(new java.awt.Font("Segoe UI", 1, 16));
        prev.setBackground(new java.awt.Color(0xE4ECEF));
        prev.setForeground(new java.awt.Color(0x10192F));
        prev.setBorderPainted(false);
        prev.setContentAreaFilled(false);
        prev.setOpaque(true);
        getContentPane().add(prev);
        prev.setBounds(235, 578, 112, 39);

        page = new javax.swing.JLabel();
        page.setFont(new java.awt.Font("Segoe UI", 1, 16));
        page.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(page);
        page.setBounds(372, 579, 132, 34);

        next = new javax.swing.JButton();
        next.setText("Next");
        next.setFont(new java.awt.Font("Segoe UI", 1, 16));
        next.setBackground(new java.awt.Color(0xE4ECEF));
        next.setForeground(new java.awt.Color(0x10192F));
        next.setBorderPainted(false);
        next.setContentAreaFilled(false);
        next.setOpaque(true);
        getContentPane().add(next);
        next.setBounds(522, 578, 115, 39);

        titleLabel = new javax.swing.JLabel();
        titleLabel.setText("Opportunity");
        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 20));
        titleLabel.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(titleLabel);
        titleLabel.setBounds(656, 192, 335, 53);

        save = new javax.swing.JButton();
        save.setText("Save");
        save.setFont(new java.awt.Font("Segoe UI", 1, 16));
        save.setBackground(new java.awt.Color(0x007F75));
        save.setForeground(new java.awt.Color(0xFFFFFF));
        save.setBorderPainted(false);
        save.setContentAreaFilled(false);
        save.setOpaque(true);
        getContentPane().add(save);
        save.setBounds(997, 199, 100, 39);

        funding = new javax.swing.JLabel();
        funding.setText("Funding");
        funding.setFont(new java.awt.Font("Segoe UI", 1, 17));
        funding.setBackground(new java.awt.Color(0xDBF8DC));
        funding.setForeground(new java.awt.Color(0x10192F));
        funding.setOpaque(true);
        getContentPane().add(funding);
        funding.setBounds(656, 248, 435, 35);

        key0 = new javax.swing.JLabel();
        key0.setText("Study level");
        key0.setFont(new java.awt.Font("Segoe UI", 1, 16));
        key0.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(key0);
        key0.setBounds(656, 294, 128, 34);

        value0 = new javax.swing.JLabel();
        value0.setFont(new java.awt.Font("Segoe UI", 0, 16));
        value0.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(value0);
        value0.setBounds(790, 294, 305, 34);

        key1 = new javax.swing.JLabel();
        key1.setText("Location");
        key1.setFont(new java.awt.Font("Segoe UI", 1, 16));
        key1.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(key1);
        key1.setBounds(656, 336, 128, 34);

        value1 = new javax.swing.JLabel();
        value1.setFont(new java.awt.Font("Segoe UI", 0, 16));
        value1.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(value1);
        value1.setBounds(790, 336, 305, 34);

        key2 = new javax.swing.JLabel();
        key2.setText("Deadline");
        key2.setFont(new java.awt.Font("Segoe UI", 1, 16));
        key2.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(key2);
        key2.setBounds(656, 378, 128, 34);

        value2 = new javax.swing.JLabel();
        value2.setFont(new java.awt.Font("Segoe UI", 0, 16));
        value2.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(value2);
        value2.setBounds(790, 378, 305, 34);

        elig = new javax.swing.JLabel();
        elig.setText("Eligibility");
        elig.setFont(new java.awt.Font("Segoe UI", 1, 19));
        elig.setForeground(new java.awt.Color(0x10192F));
        getContentPane().add(elig);
        elig.setBounds(656, 422, 350, 33);

        details = new javax.swing.JScrollPane();
        detailsTable = new javax.swing.JTextArea();
        details.setViewportView(detailsTable);
        getContentPane().add(details);
        details.setBounds(656, 459, 439, 95);

        steps = new javax.swing.JButton();
        steps.setText("View application steps");
        steps.setFont(new java.awt.Font("Segoe UI", 1, 16));
        steps.setBackground(new java.awt.Color(0x007F75));
        steps.setForeground(new java.awt.Color(0xFFFFFF));
        steps.setBorderPainted(false);
        steps.setContentAreaFilled(false);
        steps.setOpaque(true);
        getContentPane().add(steps);
        steps.setBounds(656, 569, 439, 49);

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
    private javax.swing.JButton tab0;
    private javax.swing.JButton tab1;
    private javax.swing.JButton tab2;
    private javax.swing.JButton tab3;
    private javax.swing.JButton tab4;
    private javax.swing.JButton tab5;
    private javax.swing.JButton logout;
    private javax.swing.JTextField search;
    private javax.swing.JLabel searchLabel;
    private javax.swing.JButton filters;
    private javax.swing.JButton item0;
    private javax.swing.JButton item1;
    private javax.swing.JButton item2;
    private javax.swing.JButton item3;
    private javax.swing.JButton prev;
    private javax.swing.JLabel page;
    private javax.swing.JButton next;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JButton save;
    private javax.swing.JLabel funding;
    private javax.swing.JLabel key0;
    private javax.swing.JLabel value0;
    private javax.swing.JLabel key1;
    private javax.swing.JLabel value1;
    private javax.swing.JLabel key2;
    private javax.swing.JLabel value2;
    private javax.swing.JLabel elig;
    private javax.swing.JScrollPane details;
    private javax.swing.JTextArea detailsTable;
    private javax.swing.JButton steps;
    private javax.swing.JLabel brand;
    private javax.swing.JLabel brandEnd;
    private javax.swing.JPanel line;
    private javax.swing.JPanel rail;
    private javax.swing.JLabel dbStatus;
    private javax.swing.JButton refresh;
    // End of variables declaration//GEN-END:variables
}
