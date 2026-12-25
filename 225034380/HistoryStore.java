/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.currencyconverter;
import javax.swing.table.DefaultTableModel;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class HistoryStore {

    private static final DefaultTableModel model =
            new DefaultTableModel(
                new Object[]{
                    "Amount",
                    "From",
                    "To",
                    "Exchange Rate",
                    "Result",
                    "Date and Time"
                }, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    public static DefaultTableModel getModel() {
        return model;
    }

    public static void addRecord(
            String amount,
            String from,
            String to,
            String rate,
            String result) {

        String date = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        );

        model.addRow(new Object[]{
            amount,
            from,
            to,
            rate,
            result,
            date
        });
    }

    public static void clearHistory() {
        model.setRowCount(0);
    }
}

