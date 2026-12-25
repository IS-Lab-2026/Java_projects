
package com.smartbiz.controller;

import com.smartbiz.dao.TransactionDAO;
import com.smartbiz.model.FinancialSummary;
import com.smartbiz.ui.DashboardPanel;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

public class DashboardController {
    private final DashboardPanel view;private final TransactionDAO dao;
    public DashboardController(DashboardPanel v,TransactionDAO d){view=v;dao=d;view.getApplyButton().addActionListener(e->refresh());view.getPresetBox().addActionListener(e->applyPreset());refresh();}
    private void applyPreset(){
        String p=(String)view.getPresetBox().getSelectedItem();LocalDate today=LocalDate.now(),from=null,to=null;
        if("Today".equals(p)){from=today;to=today;}
        else if("This Week".equals(p)){from=today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));to=today;}
        else if("This Month".equals(p)){from=today.withDayOfMonth(1);to=today;}
        view.setDates(from,to);refresh();
    }
    public void refresh(){
        try{
            LocalDate from=view.parseOptionalDate(view.getStartDateField().getText());
            LocalDate to=view.parseOptionalDate(view.getEndDateField().getText());
            if(from!=null&&to!=null&&from.isAfter(to)){view.showError("Start date cannot be after end date.");return;}
            FinancialSummary s=dao.summarize(from,to);view.displaySummary(s);
            view.setTransactions(dao.search(from,to,"ALL",null,""));
        }catch(Exception ex){view.showError("Dashboard could not be refreshed: "+ex.getMessage());}
    }
}
