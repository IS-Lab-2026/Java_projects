
package com.profitline.view;

import com.profitline.model.*;
import com.profitline.service.AnalyticsService;

import org.jfree.chart.*;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class AnalyticsPanel extends JPanel {

    private final AnalyticsService service;
    private final User user;

    private final JLabel revenue = new JLabel("0 RWF");
    private final JLabel gross = new JLabel("0 RWF");
    private final JLabel net = new JLabel("0 RWF");
    private final JLabel expenses = new JLabel("0 RWF");

    private final JSpinner startDate = new JSpinner(
            new SpinnerDateModel());

    private final JSpinner endDate = new JSpinner(
            new SpinnerDateModel());

    public AnalyticsPanel(AnalyticsService service, User user) {

        this.service = service;
        this.user = user;

        setLayout(new BorderLayout(15,15));
        setBackground(new Color(245,247,251));
        setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);

        top.add(new JLabel("From"));
        top.add(startDate);
        top.add(new JLabel("To"));
        top.add(endDate);

        JButton refresh = new JButton("Apply Filter");
        top.add(refresh);

        JPanel metrics = new JPanel(new GridLayout(1,4,12,12));
        metrics.setOpaque(false);

        metrics.add(card("Revenue",revenue));
        metrics.add(card("Gross Profit",gross));
        metrics.add(card("Expenses",expenses));
        metrics.add(card("Net Profit",net));

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        dataset.addValue(0,"Revenue","Current period");
        dataset.addValue(0,"Expenses","Current period");
        dataset.addValue(0,"Net Profit","Current period");

        JFreeChart chart = ChartFactory.createBarChart(
                "Financial Performance",
                "Category",
                "Amount (RWF)",
                dataset
        );

        refresh.addActionListener(e -> load(dataset));

        JPanel center = new JPanel(new BorderLayout(10,10));
        center.setOpaque(false);
        center.add(metrics,BorderLayout.NORTH);
        center.add(new ChartPanel(chart),BorderLayout.CENTER);

        add(top,BorderLayout.NORTH);
        add(center,BorderLayout.CENTER);

        load(dataset);
    }

    private JPanel card(String title,JLabel value) {
        JPanel p = new JPanel(new GridLayout(2,1,5,5));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));

        value.setFont(new Font("SansSerif",Font.BOLD,19));

        p.add(new JLabel(title));
        p.add(value);

        return p;
    }

    private void load(DefaultCategoryDataset dataset) {

        try {
            java.util.Date a = (java.util.Date) startDate.getValue();
            java.util.Date b = (java.util.Date) endDate.getValue();

            LocalDate from = a.toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();

            LocalDate to = b.toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();

            FinancialSummary s = service.getSummary(from,to,user);

            revenue.setText(s.getRevenue().toPlainString()+" RWF");
            gross.setText(s.getGrossProfit().toPlainString()+" RWF");
            expenses.setText(s.getExpenses().toPlainString()+" RWF");
            net.setText(s.getNetProfit().toPlainString()+" RWF");

            dataset.clear();
            dataset.addValue(s.getRevenue().doubleValue(),
                    "Amount","Revenue");
            dataset.addValue(s.getExpenses().doubleValue(),
                    "Amount","Expenses");
            dataset.addValue(s.getNetProfit().doubleValue(),
                    "Amount","Net Profit");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,e.getMessage());
        }
    }
}
