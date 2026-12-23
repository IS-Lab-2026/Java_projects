
package com.smartbiz.dao;

import com.smartbiz.db.DBConnection;
import com.smartbiz.model.FinancialSummary;
import com.smartbiz.model.Transaction;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {
    private static final String SELECT="SELECT t.transaction_id,t.reference_no,t.transaction_date,t.transaction_type,t.category_id,c.category_name,t.item_or_description,t.quantity,t.unit_price,t.total_amount,t.payment_method,t.notes FROM transactions t JOIN categories c ON c.category_id=t.category_id ";
    public List<Transaction> search(LocalDate from, LocalDate to, String type, Integer categoryId, String keyword) throws SQLException {
        StringBuilder sql=new StringBuilder(SELECT+"WHERE 1=1 ");
        if(from!=null) sql.append("AND t.transaction_date>=? ");
        if(to!=null) sql.append("AND t.transaction_date<=? ");
        if(type!=null && !"ALL".equals(type)) sql.append("AND t.transaction_type=? ");
        if(categoryId!=null && categoryId.intValue()>0) sql.append("AND t.category_id=? ");
        if(keyword!=null && !keyword.trim().isEmpty()) sql.append("AND (t.reference_no LIKE ? OR t.item_or_description LIKE ? OR c.category_name LIKE ? OR COALESCE(t.notes,'') LIKE ?) ");
        sql.append("ORDER BY t.transaction_date DESC,t.transaction_id DESC");
        List<Transaction> out=new ArrayList<Transaction>();
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql.toString())){
            int i=1;
            if(from!=null)p.setDate(i++,Date.valueOf(from));
            if(to!=null)p.setDate(i++,Date.valueOf(to));
            if(type!=null && !"ALL".equals(type))p.setString(i++,type);
            if(categoryId!=null && categoryId.intValue()>0)p.setInt(i++,categoryId.intValue());
            if(keyword!=null && !keyword.trim().isEmpty()){String k="%"+keyword.trim()+"%";for(int x=0;x<4;x++)p.setString(i++,k);}
            try(ResultSet r=p.executeQuery()){while(r.next())out.add(map(r));}
        }
        return out;
    }
    private Transaction map(ResultSet r)throws SQLException{
        return new Transaction(r.getInt("transaction_id"),r.getString("reference_no"),r.getDate("transaction_date").toLocalDate(),
            r.getString("transaction_type"),r.getInt("category_id"),r.getString("category_name"),r.getString("item_or_description"),
            r.getInt("quantity"),r.getBigDecimal("unit_price"),r.getBigDecimal("total_amount"),r.getString("payment_method"),r.getString("notes"));
    }
    public void insert(Transaction t)throws SQLException{
        String sql="INSERT INTO transactions(reference_no,transaction_date,transaction_type,category_id,item_or_description,quantity,unit_price,total_amount,payment_method,notes) VALUES(?,?,?,?,?,?,?,?,?,?)";
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){
            bind(p,t);p.executeUpdate();
        }
    }
    public void update(Transaction t)throws SQLException{
        String sql="UPDATE transactions SET transaction_date=?,transaction_type=?,category_id=?,item_or_description=?,quantity=?,unit_price=?,total_amount=?,payment_method=?,notes=? WHERE transaction_id=?";
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){
            p.setDate(1,Date.valueOf(t.getTransactionDate()));p.setString(2,t.getTransactionType());p.setInt(3,t.getCategoryId());
            p.setString(4,t.getItemOrDescription());p.setInt(5,t.getQuantity());p.setBigDecimal(6,t.getUnitPrice());p.setBigDecimal(7,t.getTotalAmount());
            p.setString(8,t.getPaymentMethod());p.setString(9,t.getNotes());p.setInt(10,t.getTransactionId());p.executeUpdate();
        }
    }
    private void bind(PreparedStatement p,Transaction t)throws SQLException{
        p.setString(1,t.getReferenceNo());p.setDate(2,Date.valueOf(t.getTransactionDate()));p.setString(3,t.getTransactionType());
        p.setInt(4,t.getCategoryId());p.setString(5,t.getItemOrDescription());p.setInt(6,t.getQuantity());p.setBigDecimal(7,t.getUnitPrice());
        p.setBigDecimal(8,t.getTotalAmount());p.setString(9,t.getPaymentMethod());p.setString(10,t.getNotes());
    }
    public void delete(int id)throws SQLException{
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM transactions WHERE transaction_id=?")){
            p.setInt(1,id);p.executeUpdate();
        }
    }
    public FinancialSummary summarize(LocalDate from,LocalDate to)throws SQLException{
        FinancialSummary s=new FinancialSummary();
        String sql="SELECT transaction_type,COALESCE(SUM(total_amount),0) amount FROM transactions WHERE (? IS NULL OR transaction_date>=?) AND (? IS NULL OR transaction_date<=?) GROUP BY transaction_type";
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){
            if(from==null){p.setNull(1,Types.DATE);p.setNull(2,Types.DATE);}else{p.setDate(1,Date.valueOf(from));p.setDate(2,Date.valueOf(from));}
            if(to==null){p.setNull(3,Types.DATE);p.setNull(4,Types.DATE);}else{p.setDate(3,Date.valueOf(to));p.setDate(4,Date.valueOf(to));}
            try(ResultSet r=p.executeQuery()){while(r.next()){String type=r.getString(1);if("SALE".equals(type))s.setTotalSales(r.getBigDecimal(2));else if("COGS".equals(type))s.setCogs(r.getBigDecimal(2));else if("EXPENSE".equals(type))s.setOperatingExpenses(r.getBigDecimal(2));}}
        }
        return s;
    }
    public String nextReference()throws SQLException{
        String prefix="SBZ-"+LocalDate.now().getYear()+"-";
        int next=1;
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT COUNT(*)+1 FROM transactions WHERE reference_no LIKE ?")){
            p.setString(1,prefix+"%");try(ResultSet r=p.executeQuery()){if(r.next())next=r.getInt(1);}
        }
        return prefix+String.format("%04d",next);
    }
}
