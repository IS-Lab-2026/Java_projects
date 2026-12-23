
package com.smartbiz.controller;

import com.smartbiz.dao.CategoryDAO;
import com.smartbiz.dao.TransactionDAO;
import com.smartbiz.model.Category;
import com.smartbiz.model.Transaction;
import com.smartbiz.ui.RecordsFilterPanel;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class RecordsFilterController {
    private final RecordsFilterPanel view;private final TransactionDAO dao;private final CategoryDAO categoryDAO;
    public RecordsFilterController(RecordsFilterPanel v,TransactionDAO d,CategoryDAO c){view=v;dao=d;categoryDAO=c;wire();loadCategories();refresh();}
    private void wire(){view.getSearchButton().addActionListener(e->refresh());view.getResetButton().addActionListener(e->{view.resetFilters();refresh();});view.getTypeBox().addActionListener(e->loadCategories());}
    private void loadCategories(){try{List<Category> cs=categoryDAO.findByType((String)view.getTypeBox().getSelectedItem());view.setCategories(cs);}catch(SQLException ex){view.showError(ex.getMessage());}}
    public void refresh(){
        try{LocalDate from=view.parseDate(view.getFromField().getText()),to=view.parseDate(view.getToField().getText());
            if(from!=null&&to!=null&&from.isAfter(to))throw new IllegalArgumentException("Start date cannot be after end date.");
            Category c=(Category)view.getCategoryBox().getSelectedItem();
            List<Transaction> list=dao.search(from,to,(String)view.getTypeBox().getSelectedItem(),c==null?null:c.getCategoryId(),view.getKeywordField().getText());
            view.setTransactions(list);
        }catch(Exception ex){view.showError("Filter failed: "+ex.getMessage());}
    }
}
