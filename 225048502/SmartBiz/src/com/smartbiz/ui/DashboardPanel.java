
package com.smartbiz.ui;

import com.smartbiz.model.FinancialSummary;
import com.smartbiz.model.Transaction;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class DashboardPanel extends JPanel {
    private JTextField startDateField=new JTextField(10),endDateField=new JTextField(10);
    private JComboBox<String> presetBox=new JComboBox<String>(new String[]{"Custom","Today","This Week","This Month","All Time"});
    private JButton applyButton=new JButton("Apply");
    private JLabel sales=new JLabel("0.00"),cogs=new JLabel("0.00"),expenses=new JLabel("0.00"),profit=new JLabel("0.00");
    private JTable table=new JTable();
    public DashboardPanel(){
        setLayout(new BorderLayout(10,10));JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Period:"));top.add(presetBox);top.add(new JLabel("From (YYYY-MM-DD):"));top.add(startDateField);top.add(new JLabel("To:"));top.add(endDateField);top.add(applyButton);add(top,BorderLayout.NORTH);
        JPanel cards=new JPanel(new GridLayout(1,4,10,10));cards.add(card("Total Sales",sales));cards.add(card("COGS",cogs));cards.add(card("Operating Expenses",expenses));cards.add(card("Estimated Profit / Loss",profit));
        JPanel center=new JPanel(new BorderLayout(5,5));center.add(cards,BorderLayout.NORTH);center.add(new JScrollPane(table),BorderLayout.CENTER);add(center,BorderLayout.CENTER);
        setDates(LocalDate.now().withDayOfMonth(1),LocalDate.now());
    }
    private JPanel card(String title,JLabel value){JPanel p=new JPanel(new BorderLayout());p.setBorder(BorderFactory.createTitledBorder(title));value.setFont(value.getFont().deriveFont(Font.BOLD,20f));p.add(value);return p;}
    public JButton getApplyButton(){return applyButton;}public JComboBox<String> getPresetBox(){return presetBox;}public JTextField getStartDateField(){return startDateField;}public JTextField getEndDateField(){return endDateField;}
    public void setDates(LocalDate a,LocalDate b){startDateField.setText(a==null?"":a.toString());endDateField.setText(b==null?"":b.toString());}
    public LocalDate parseOptionalDate(String s){return s==null||s.trim().isEmpty()?null:LocalDate.parse(s.trim());}
    public void displaySummary(FinancialSummary s){sales.setText(money(s.getTotalSales()));cogs.setText(money(s.getCogs()));expenses.setText(money(s.getOperatingExpenses()));BigDecimal p=s.getProfitLoss();profit.setText(money(p));profit.setForeground(p.signum()<0?Color.RED:new Color(0,130,60));}
    private String money(BigDecimal b){return String.format("%,.2f",b);}
    public void setTransactions(List<Transaction> rows){DefaultTableModel m=new DefaultTableModel(new Object[]{"Date","Reference","Type","Category","Description","Qty","Unit Price","Total","Payment"},0){public boolean isCellEditable(int r,int c){return false;}};for(Transaction t:rows)m.addRow(new Object[]{t.getTransactionDate(),t.getReferenceNo(),t.getTransactionType(),t.getCategoryName(),t.getItemOrDescription(),t.getQuantity(),t.getUnitPrice(),t.getTotalAmount(),t.getPaymentMethod()});table.setModel(m);}
    public void showError(String s){JOptionPane.showMessageDialog(this,s,"SmartBiz",JOptionPane.ERROR_MESSAGE);}
}
