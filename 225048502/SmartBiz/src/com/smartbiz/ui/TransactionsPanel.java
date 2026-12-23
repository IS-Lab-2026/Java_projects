
package com.smartbiz.ui;

import com.smartbiz.model.Category;
import com.smartbiz.model.Transaction;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class TransactionsPanel extends JPanel {
    private JTextField dateField=new JTextField("2026-01-01",10),descriptionField=new JTextField(18),quantityField=new JTextField("1",5),unitPriceField=new JTextField(8);
    private JComboBox<String> typeBox=new JComboBox<String>(new String[]{"SALE","COGS","EXPENSE"});
    private JComboBox<Category> categoryBox=new JComboBox<Category>();
    private JComboBox<String> paymentBox=new JComboBox<String>(new String[]{"Cash","Mobile Money","Bank Transfer","Card"});
    private JTextArea notesArea=new JTextArea(2,18);private JTable table=new JTable();
    private JButton saveButton=new JButton("Save"),deleteButton=new JButton("Delete"),clearButton=new JButton("Clear"),refreshButton=new JButton("Refresh");
    private int selectedId=-1;private List<Transaction> rows;
    private Runnable dataChanged;
    public TransactionsPanel(){
        setLayout(new BorderLayout(8,8));JPanel form=new JPanel(new GridBagLayout());form.setBorder(BorderFactory.createTitledBorder("Transaction details"));
        GridBagConstraints g=new GridBagConstraints();g.insets=new Insets(3,4,3,4);g.fill=GridBagConstraints.HORIZONTAL;
        addField(form,g,0,"Date (YYYY-MM-DD)",dateField);addField(form,g,1,"Type",typeBox);addField(form,g,2,"Category",categoryBox);addField(form,g,3,"Description",descriptionField);
        addField(form,g,4,"Quantity",quantityField);addField(form,g,5,"Unit price",unitPriceField);addField(form,g,6,"Payment",paymentBox);addField(form,g,7,"Notes",new JScrollPane(notesArea));
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.LEFT));buttons.add(saveButton);buttons.add(deleteButton);buttons.add(clearButton);buttons.add(refreshButton);
        JPanel north=new JPanel(new BorderLayout());north.add(form,BorderLayout.CENTER);north.add(buttons,BorderLayout.SOUTH);add(north,BorderLayout.NORTH);add(new JScrollPane(table),BorderLayout.CENTER);
    }
    private void addField(JPanel p,GridBagConstraints g,int y,String label,Component c){g.gridx=0;g.gridy=y;g.weightx=0;p.add(new JLabel(label),g);g.gridx=1;g.weightx=1;p.add(c,g);}
    public JButton getSaveButton(){return saveButton;}public JButton getDeleteButton(){return deleteButton;}public JButton getClearButton(){return clearButton;}public JButton getRefreshButton(){return refreshButton;}
    public JComboBox<String> getTypeBox(){return typeBox;}public JComboBox<Category> getCategoryBox(){return categoryBox;}public JComboBox<String> getPaymentBox(){return paymentBox;}
    public JTextField getDateField(){return dateField;}public JTextField getDescriptionField(){return descriptionField;}public JTextField getQuantityField(){return quantityField;}public JTextField getUnitPriceField(){return unitPriceField;}public JTextArea getNotesArea(){return notesArea;}public JTable getTable(){return table;}
    public int getSelectedId(){return selectedId;}public void setCategories(List<Category> c){categoryBox.removeAllItems();for(Category x:c)categoryBox.addItem(x);}
    public void selectCategory(int id){for(int i=0;i<categoryBox.getItemCount();i++)if(categoryBox.getItemAt(i).getCategoryId()==id){categoryBox.setSelectedIndex(i);break;}}
    public void setTransactions(List<Transaction> list){rows=list;DefaultTableModel m=new DefaultTableModel(new Object[]{"ID","Date","Reference","Type","Category","Description","Qty","Unit Price","Total"},0){public boolean isCellEditable(int r,int c){return false;}};for(Transaction t:list)m.addRow(new Object[]{t.getTransactionId(),t.getTransactionDate(),t.getReferenceNo(),t.getTransactionType(),t.getCategoryName(),t.getItemOrDescription(),t.getQuantity(),t.getUnitPrice(),t.getTotalAmount()});table.setModel(m);table.getColumnModel().getColumn(0).setMinWidth(0);table.getColumnModel().getColumn(0).setMaxWidth(0);}
    public Transaction getTransactionAt(int row){return rows==null||row<0||row>=rows.size()?null:rows.get(row);}
    public void loadForm(Transaction t){selectedId=t.getTransactionId();dateField.setText(t.getTransactionDate().toString());typeBox.setSelectedItem(t.getTransactionType());descriptionField.setText(t.getItemOrDescription());quantityField.setText(String.valueOf(t.getQuantity()));unitPriceField.setText(t.getUnitPrice().toPlainString());paymentBox.setSelectedItem(t.getPaymentMethod());notesArea.setText(t.getNotes());saveButton.setText("Update");}
    public void clearForm(){selectedId=-1;dateField.setText(java.time.LocalDate.now().toString());descriptionField.setText("");quantityField.setText("1");unitPriceField.setText("");notesArea.setText("");saveButton.setText("Save");table.clearSelection();}
    public void notifyDataChanged(){if(dataChanged!=null)dataChanged.run();}public void setDataChanged(Runnable r){dataChanged=r;}
    public void showError(String s){JOptionPane.showMessageDialog(this,s,"SmartBiz",JOptionPane.ERROR_MESSAGE);}public void showInfo(String s){JOptionPane.showMessageDialog(this,s,"SmartBiz",JOptionPane.INFORMATION_MESSAGE);}
}
