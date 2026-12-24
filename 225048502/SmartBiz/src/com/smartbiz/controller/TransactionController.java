
package com.smartbiz.controller;

import com.smartbiz.dao.CategoryDAO;
import com.smartbiz.dao.TransactionDAO;
import com.smartbiz.model.Category;
import com.smartbiz.model.Transaction;
import com.smartbiz.ui.TransactionsPanel;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.JOptionPane;

public class TransactionController {
    private final TransactionsPanel view; private final TransactionDAO dao; private final CategoryDAO categories;
    public TransactionController(TransactionsPanel v,TransactionDAO d,CategoryDAO c){view=v;dao=d;categories=c;wire();loadCategories();refresh();}
    private void wire(){
        view.getSaveButton().addActionListener(e->save());
        view.getDeleteButton().addActionListener(e->delete());
        view.getClearButton().addActionListener(e->view.clearForm());
        view.getRefreshButton().addActionListener(e->refresh());
        view.getTypeBox().addActionListener(e->loadCategories());
        view.getTable().getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting())loadSelected();});
    }
    private void loadCategories(){try{String type=(String)view.getTypeBox().getSelectedItem();List<Category> list=categories.findByType(type==null?"ALL":type);view.setCategories(list);}catch(SQLException ex){view.showError("Could not load categories: "+ex.getMessage());}}
    public void refresh(){try{view.setTransactions(dao.search(null,null,"ALL",null,""));}catch(SQLException ex){view.showError("Could not load records: "+ex.getMessage());}}
    private void save(){
        try{
            String dateText=view.getDateField().getText().trim();LocalDate date=LocalDate.parse(dateText);
            String type=(String)view.getTypeBox().getSelectedItem();Category cat=(Category)view.getCategoryBox().getSelectedItem();
            if(cat==null)throw new IllegalArgumentException("Select a category.");
            if(!cat.getTransactionType().equals(type))throw new IllegalArgumentException("Category must match transaction type.");
            String desc=view.getDescriptionField().getText().trim();if(desc.isEmpty())throw new IllegalArgumentException("Description is required.");
            int qty=Integer.parseInt(view.getQuantityField().getText().trim());BigDecimal price=new BigDecimal(view.getUnitPriceField().getText().trim());
            if(qty<=0||price.compareTo(BigDecimal.ZERO)<=0)throw new IllegalArgumentException("Quantity and unit price must be positive.");
            Transaction t=new Transaction();t.setTransactionDate(date);t.setTransactionType(type);t.setCategoryId(cat.getCategoryId());
            t.setItemOrDescription(desc);t.setQuantity(qty);t.setUnitPrice(price);t.setTotalAmount(price.multiply(BigDecimal.valueOf(qty)));
            t.setPaymentMethod((String)view.getPaymentBox().getSelectedItem());t.setNotes(view.getNotesArea().getText().trim());
            if(view.getSelectedId()>0){t.setTransactionId(view.getSelectedId());dao.update(t);view.showInfo("Record updated successfully.");}
            else{t.setReferenceNo(dao.nextReference());dao.insert(t);view.showInfo("Record saved successfully. Reference: "+t.getReferenceNo());}
            view.clearForm();refresh();view.notifyDataChanged();
        }catch(DateTimeParseException ex){view.showError("Enter a valid date in YYYY-MM-DD format.");}
        catch(NumberFormatException ex){view.showError("Quantity must be a whole number and unit price must be numeric.");}
        catch(IllegalArgumentException ex){view.showError(ex.getMessage());}
        catch(SQLException ex){view.showError("Database operation failed: "+ex.getMessage());}
    }
    private void delete(){
        int id=view.getSelectedId();if(id<=0){view.showError("Select a record first.");return;}
        if(JOptionPane.showConfirmDialog(view,"Delete the selected record?","Confirm delete",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        try{dao.delete(id);view.clearForm();refresh();view.notifyDataChanged();view.showInfo("Record deleted.");}
        catch(SQLException ex){view.showError("Delete failed: "+ex.getMessage());}
    }
    private void loadSelected(){
        int row=view.getTable().getSelectedRow();if(row<0)return;
        Transaction t=view.getTransactionAt(row);if(t==null)return;
        view.loadForm(t);loadCategories();view.selectCategory(t.getCategoryId());
    }
}
