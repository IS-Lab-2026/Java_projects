package beyond;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.math.BigDecimal;

public class Main {
    static final Color NAVY=new Color(15,40,80);
    public static void main(String[] args) {
        SwingUtilities.invokeLater(()->{
            UIManager.put("Button.gradient",null);
            new WelcomeFrame().setVisible(true);
        });
    }

    interface Action { void run() throws Exception; }
    static void attempt(Component owner,Action action) {
        try { action.run(); }
        catch(Exception ex) {
            String message=ex.getMessage();
            if(ex instanceof java.sql.SQLException sql) {
                message=switch(sql.getErrorCode()) {
                    case 1062 -> "Username already exists.";
                    case 1451 -> "Sponsor is assigned to a request. Unassign first.";
                    case 1406 -> "One of the fields is too long.";
                    default -> "Could not complete database operation. Check XAMPP and refresh.";
                };
            }
            JOptionPane.showMessageDialog(owner,message,"Beyond Class",JOptionPane.WARNING_MESSAGE);
        }
    }

    static void open(JFrame from,JFrame to) {
        to.setVisible(true);
        from.dispose();
    }
    static boolean confirm(Component owner,String question) {
        return JOptionPane.showConfirmDialog(owner,question,"Beyond Class",
            JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
    }
    static String required(String value) throws Exception {
        if(value==null || value.isBlank()) throw new Exception("Please complete all required fields.");
        return value.strip();
    }
    static String phone(String value) throws Exception {
        if(!value.strip().matches("[+]?[0-9]{7,15}")) throw new Exception("Enter 7–15 phone digits, optionally starting with +.");
        return value.strip();
    }
    static BigDecimal money(String text) throws Exception {
        if(text.isBlank()) return BigDecimal.ZERO;
        if(!text.strip().matches("[0-9]{1,10}([.][0-9]{1,2})?")) throw new Exception("Enter a positive amount or zero without commas.");
        return new BigDecimal(text.strip());
    }
    static int selected(JTable t) throws Exception {
        if(t.getSelectedRow()<0) throw new Exception("Select a row first.");
        return (int)t.getValueAt(t.getSelectedRow(),0);
    }
    static void showRows(JTable t,DefaultTableModel data) {
        t.setModel(data);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setRowHeight(29);
        t.getTableHeader().setFont(new Font("Dialog",Font.BOLD,14));
        t.getTableHeader().setReorderingAllowed(false);
        t.getColumnModel().getColumn(0).setMaxWidth(65);
        for(int i=0;i<t.getColumnCount();i++) if(t.getColumnName(i).equals("Status"))
            t.getColumnModel().getColumn(i).setCellRenderer(new DefaultTableCellRenderer(){
                public Component getTableCellRendererComponent(JTable table,Object value,boolean selected,boolean focus,int row,int col){
                    super.getTableCellRendererComponent(table,value,selected,focus,row,col);
                    setFont(table.getFont().deriveFont(Font.BOLD));
                    setForeground(switch(value.toString()){
                        case "Approved" -> new Color(0,123,50);
                        case "Completed" -> new Color(0,70,200);
                        case "Rejected" -> Color.RED.darker();
                        default -> new Color(182,85,0);
                    });
                    return this;
                }
            });
    }
}
