
package com.smartbiz.ui;

import com.smartbiz.model.Category;
import com.smartbiz.model.Transaction;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class RecordsFilterPanel extends JPanel {
    private JTextField fromField=new JTextField(10),toField=new JTextField(10),keywordField=new JTextField(15);
    private JComboBox<String> typeBox=new JComboBox<String>(new String[]{"ALL","SALE","COGS","EXPENSE"});
    private JComboBox<Category> categoryBox=new JComboBox<Category>();
    private JButton searchButton=new JButton("Search"),resetButton=new JButton("Reset");
    private JTable table=new JTable();private JLabel countLabel=new JLabel("0 records | Total: 0.00");
    public RecordsFilterPanel(){
        setLayout(new BorderLayout(8,8));JPanel f=new JPanel(new FlowLayout(FlowLayout.LEFT));f.add(new JLabel("From"));f.add(fromField);f.add(new JLabel("To"));f.add(toField);f.add(new JLabel("Type"));f.add(typeBox);f.add(new JLabel("Category"));f.add(categoryBox);f.add(new JLabel("Keyword"));f.add(keywordField);f.add(searchButton);f.add(resetButton);
        add(f,BorderLayout.NORTH);add(new JScrollPane(table),BorderLayout.CENTER);add(countLabel,BorderLayout.SOUTH);
    }
    public JTextField getFromField(){return fromField;}public JTextField getToField(){return toField;}public JTextField getKeywordField(){return keywordField;}
    public JComboBox<String> getTypeBox(){return typeBox;}public JComboBox<Category> getCategoryBox(){return categoryBox;}public JButton getSearchButton(){return searchButton;}public JButton getResetButton(){return resetButton;}
    public void setCategories(List<Category> cs){categoryBox.removeAllItems();categoryBox.addItem(new Category(0,"All categories","ALL"));for(Category c:cs)categoryBox.addItem(c);}
    public LocalDate parseDate(String s){return s==null||s.trim().isEmpty()?null:LocalDate.parse(s.trim());}
    public void resetFilters(){fromField.setText("");toField.setText("");keywordField.setText("");typeBox.setSelectedItem("ALL");categoryBox.setSelectedIndex(0);}
    public void setTransactions(List<Transaction> list){DefaultTableModel m=new DefaultTableModel(new Object[]{"Date","Reference","Type","Category","Description","Qty","Unit Price","Total","Payment"},0){public boolean isCellEditable(int r,int c){return false;}};BigDecimal total=BigDecimal.ZERO;for(Transaction t:list){m.addRow(new Object[]{t.getTransactionDate(),t.getReferenceNo(),t.getTransactionType(),t.getCategoryName(),t.getItemOrDescription(),t.getQuantity(),t.getUnitPrice(),t.getTotalAmount(),t.getPaymentMethod()});total=total.add(t.getTotalAmount());}table.setModel(m);countLabel.setText(list.size()+" records | Filtered total: "+total.toPlainString());}
    public void showError(String s){JOptionPane.showMessageDialog(this,s,"SmartBiz",JOptionPane.ERROR_MESSAGE);}
}
