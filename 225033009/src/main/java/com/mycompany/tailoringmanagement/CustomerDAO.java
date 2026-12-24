package com.mycompany.tailoringmanagement;
import java.sql.*;
import java.util.*;
public class CustomerDAO {
 public List<CustomerModel> find(String search) throws SQLException {
  List<CustomerModel> rows=new ArrayList<>();
  try(Connection c=DatabaseConnection.getConnection(); PreparedStatement s=c.prepareStatement("SELECT customer_id,full_name,phone,address FROM customers WHERE full_name LIKE ? OR phone LIKE ? ORDER BY customer_id DESC")){
   s.setString(1,"%"+search+"%");s.setString(2,"%"+search+"%");
   try(ResultSet r=s.executeQuery()){while(r.next()) rows.add(new CustomerModel(r.getInt(1),r.getString(2),r.getString(3),r.getString(4)));}
  } return rows;
 }
 public int save(CustomerModel m) throws SQLException {return write("INSERT INTO customers(full_name,phone,address) VALUES(?,?,?)",m,false);}
 public int update(CustomerModel m) throws SQLException {return write("UPDATE customers SET full_name=?,phone=?,address=? WHERE customer_id=?",m,true);}
 private int write(String sql,CustomerModel m,boolean update) throws SQLException {
  try(Connection c=DatabaseConnection.getConnection();PreparedStatement s=c.prepareStatement(sql)){s.setString(1,m.getName());s.setString(2,m.getPhone());s.setString(3,m.getAddress());if(update)s.setInt(4,m.getId());return s.executeUpdate();}
 }
 public int delete(int id) throws SQLException {try(Connection c=DatabaseConnection.getConnection();PreparedStatement s=c.prepareStatement("DELETE FROM customers WHERE customer_id=?")){s.setInt(1,id);return s.executeUpdate();}}
}
