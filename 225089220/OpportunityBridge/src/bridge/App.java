package bridge;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.*;
import java.awt.*;
import java.util.List;

public class App {
    static String uid;
    static final Color TEAL=new Color(0x007F75), NAVY=new Color(0x002040);
    public static void main(String[] args){
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                WelcomeFrame welcome = new WelcomeFrame();
                welcome.setVisible(true);
            }
        });
    }
    interface Job {void run() throws Exception;}
    static void attempt(Job job,JLabel status){
        try{job.run();}
        catch(Exception ex){
            if(status!=null){
                status.setForeground(Color.RED.darker());
                status.setText("Database unavailable. Start MySQL in XAMPP and click Refresh. "+ex.getMessage());
                status.setToolTipText(ex.toString());
            }else JOptionPane.showMessageDialog(null,ex instanceof java.sql.SQLIntegrityConstraintViolationException?
                "This email is already in use.":ex.getMessage(),"Opportunity Bridge",JOptionPane.WARNING_MESSAGE);
        }
    }
    static void connected(JLabel label){
        label.setForeground(TEAL);
        label.setText("Database connected");
        label.setToolTipText(null);
    }
    // Each button calls its own action when the user clicks it.
    static void bind(AbstractButton button, Job action) {
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                attempt(action, null);
            }
        });
    }
    static void go(JFrame from,JFrame to){to.setVisible(true);from.dispose();}
    static void logout(JFrame frame){uid=null;go(frame,new WelcomeFrame());}
    static void watch(JTextField f,String hint,Job job){
        f.setToolTipText(hint);
        f.getDocument().addDocumentListener(new DocumentListener(){
            public void changedUpdate(DocumentEvent e){attempt(job,null);}
            public void insertUpdate(DocumentEvent e){changedUpdate(e);}
            public void removeUpdate(DocumentEvent e){changedUpdate(e);}
        });
    }
    static void table(JTable t,String[] columns,List<String[]> records,int... indices){
        DefaultTableModel model=new DefaultTableModel(columns,0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        for(String[] row:records){
            Object[] values=new Object[indices.length];
            for(int i=0;i<indices.length;i++)values[i]=row[indices[i]];
            model.addRow(values);
        }
        t.setModel(model);
        t.setRowHeight(31);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setSelectionBackground(new Color(0xCCF5EB));
        t.setSelectionForeground(NAVY);
        t.setFont(new Font("Segoe UI",0,14));
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setFont(t.getFont().deriveFont(Font.BOLD));
        if(!records.isEmpty())t.setRowSelectionInterval(0,0);
    }
    static void validateUser(String name,String email)throws Exception{
        if(name.isBlank()||!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))throw new Exception("Enter a name and valid email.");
    }
    static void adminNav(JFrame f,JButton a,JButton b,JButton c,JButton out){
        bind(a,()->go(f,new AdminDashboard()));
        bind(b,()->go(f,new ManageOpportunitiesFrame()));
        bind(c,()->go(f,new ManageUsersFrame()));
        bind(out,()->logout(f));
    }
    static String html(String text){
        return text.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }
}
