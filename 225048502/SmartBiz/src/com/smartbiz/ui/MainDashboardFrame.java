
package com.smartbiz.ui;

import com.smartbiz.controller.DashboardController;
import com.smartbiz.controller.RecordsFilterController;
import com.smartbiz.controller.TransactionController;
import com.smartbiz.dao.CategoryDAO;
import com.smartbiz.dao.TransactionDAO;
import com.smartbiz.db.DBConnection;
import java.awt.*;
import javax.swing.*;

public class MainDashboardFrame extends JFrame {
    private DashboardPanel dashboardPanel;private TransactionsPanel transactionsPanel;private RecordsFilterPanel recordsPanel;
    public MainDashboardFrame(){
        setTitle("SmartBiz - Small Business Sales and Expense Tracker");setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);setSize(1180,760);setLocationRelativeTo(null);
        try{DBConnection.testConnection();}catch(Exception ex){JOptionPane.showMessageDialog(this,"Cannot connect to smartbiz_db. Start XAMPP MySQL, import database/smartbiz_db.sql, and add MySQL Connector/J to Libraries.\n\nDetails: "+ex.getMessage(),"Database connection error",JOptionPane.ERROR_MESSAGE);return;}
        TransactionDAO transactionDAO=new TransactionDAO();CategoryDAO categoryDAO=new CategoryDAO();
        dashboardPanel=new DashboardPanel();transactionsPanel=new TransactionsPanel();recordsPanel=new RecordsFilterPanel();
        JTabbedPane tabs=new JTabbedPane();tabs.addTab("Dashboard",dashboardPanel);tabs.addTab("Transactions",transactionsPanel);tabs.addTab("Search & Filter",recordsPanel);
        JLabel header=new JLabel("  SMARTBIZ  |  Sales, Costs & Expenses",SwingConstants.LEFT);header.setFont(new Font("SansSerif",Font.BOLD,22));header.setBorder(BorderFactory.createEmptyBorder(12,10,12,10));
        add(header,BorderLayout.NORTH);add(tabs,BorderLayout.CENTER);
        new DashboardController(dashboardPanel,transactionDAO);
        new TransactionController(transactionsPanel,transactionDAO,categoryDAO);
        new RecordsFilterController(recordsPanel,transactionDAO,categoryDAO);
        transactionsPanel.setDataChanged(()->{dashboardPanel.getApplyButton().doClick();});
    }
}
