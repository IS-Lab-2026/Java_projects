package com.mycompany.tailoringmanagement;
import java.sql.*;
import java.util.*;
public class OrderDAO {
 public List<OrderModel> find(String search)throws SQLException{
  var list=new ArrayList<OrderModel>();
  String sql="SELECT o.*,c.full_name,(SELECT MIN(measurement_id) FROM order_measurements WHERE order_id=o.order_id) AS measurement_id FROM orders o JOIN customers c ON c.customer_id=o.customer_id WHERE c.full_name LIKE ? OR c.phone LIKE ? OR o.garment_type LIKE ? ORDER BY o.order_id DESC";
  try(var c=DatabaseConnection.getConnection();var s=c.prepareStatement(sql)){for(int i=1;i<=3;i++)s.setString(i,"%"+search+"%");try(var r=s.executeQuery()){while(r.next()){var d=r.getDate("delivery_date");list.add(new OrderModel(r.getInt("order_id"),r.getInt("customer_id"),r.getString("full_name"),r.getString("garment_type"),r.getString("fabric"),r.getInt("quantity"),r.getBigDecimal("total_price"),r.getDate("order_date").toLocalDate(),d==null?null:d.toLocalDate(),r.getString("status"),r.getString("notes"),r.getObject("measurement_id",Integer.class)));}}}return list;
 }
 private void lockPending(Connection c,int id)throws SQLException{try(var s=c.prepareStatement("SELECT status FROM orders WHERE order_id=? FOR UPDATE")){s.setInt(1,id);try(var r=s.executeQuery()){if(!r.next()||!"Pending".equals(r.getString(1)))throw new SQLException("Only pending orders can be changed or deleted.");}}try(var s=c.prepareStatement("SELECT payment_id FROM payments WHERE order_id=? LIMIT 1")){s.setInt(1,id);try(var r=s.executeQuery()){if(r.next())throw new SQLException("Orders with payments cannot be changed or deleted.");}}}
 public void save(OrderModel o,boolean update)throws SQLException{
 try(var c=DatabaseConnection.getConnection()){c.setAutoCommit(false);try{int id=o.id();if(update)lockPending(c,id);
 String sql=update?"UPDATE orders SET garment_type=?,fabric=?,quantity=?,total_price=?,order_date=?,delivery_date=?,notes=? WHERE order_id=? AND customer_id=?":"INSERT INTO orders(garment_type,fabric,quantity,total_price,order_date,delivery_date,notes,customer_id) VALUES(?,?,?,?,?,?,?,?)";
 try(var s=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){s.setString(1,o.garment());s.setString(2,o.fabric());s.setInt(3,o.quantity());s.setBigDecimal(4,o.total());s.setDate(5,java.sql.Date.valueOf(o.orderDate()));s.setDate(6,o.delivery()==null?null:java.sql.Date.valueOf(o.delivery()));s.setString(7,o.notes());if(update){s.setInt(8,id);s.setInt(9,o.customerId());}else s.setInt(8,o.customerId());s.executeUpdate();if(!update)try(var r=s.getGeneratedKeys()){if(!r.next())throw new SQLException("Missing order ID");id=r.getInt(1);}}
 if(update)unlink(c,id);if(o.measurementId()!=null)try(var s=c.prepareStatement("INSERT INTO order_measurements(order_id,measurement_id) SELECT ?,measurement_id FROM measurements WHERE measurement_id=? AND customer_id=?")){s.setInt(1,id);s.setInt(2,o.measurementId());s.setInt(3,o.customerId());if(s.executeUpdate()!=1)throw new SQLException("Measurement does not belong to customer.");}c.commit();}catch(SQLException|RuntimeException e){c.rollback();throw e;}}
 }
 private void unlink(Connection c,int id)throws SQLException{try(var s=c.prepareStatement("DELETE FROM order_measurements WHERE order_id=?")){s.setInt(1,id);s.executeUpdate();}}
 public void delete(int id)throws SQLException{try(var c=DatabaseConnection.getConnection()){c.setAutoCommit(false);try{lockPending(c,id);unlink(c,id);try(var s=c.prepareStatement("DELETE FROM orders WHERE order_id=?")){s.setInt(1,id);s.executeUpdate();}c.commit();}catch(SQLException|RuntimeException e){c.rollback();throw e;}}}
}
