package com.mycompany.tailoringmanagement;
import java.sql.*;
import java.util.*;
public class MeasurementDAO {
 public List<MeasurementModel> find(String search) throws SQLException {
  List<MeasurementModel> result=new ArrayList<>();
  String sql="SELECT m.*,c.full_name,c.phone FROM measurements m JOIN customers c ON c.customer_id=m.customer_id WHERE c.full_name LIKE ? OR c.phone LIKE ? ORDER BY m.measurement_id DESC";
  try(Connection c=DatabaseConnection.getConnection();PreparedStatement s=c.prepareStatement(sql)){
   s.setString(1,"%"+search+"%");s.setString(2,"%"+search+"%");
   try(ResultSet r=s.executeQuery()){while(r.next())result.add(new MeasurementModel(r.getInt("measurement_id"),r.getInt("customer_id"),r.getString("full_name"),r.getString("phone"),r.getBigDecimal("chest"),r.getBigDecimal("waist"),r.getBigDecimal("hips"),r.getBigDecimal("shoulder"),r.getBigDecimal("sleeve_length"),r.getBigDecimal("garment_length"),r.getBigDecimal("inseam"),r.getBigDecimal("neck"),r.getString("notes"),r.getTimestamp("measured_at")));}
  }return result;
 }
 public int save(MeasurementModel m) throws SQLException {return write("INSERT INTO measurements(customer_id,chest,waist,hips,shoulder,sleeve_length,garment_length,inseam,neck,notes) VALUES(?,?,?,?,?,?,?,?,?,?)",m,false);}
 public int update(MeasurementModel m) throws SQLException {return write("UPDATE measurements SET chest=?,waist=?,hips=?,shoulder=?,sleeve_length=?,garment_length=?,inseam=?,neck=?,notes=? WHERE measurement_id=? AND customer_id=? AND NOT EXISTS (SELECT 1 FROM order_measurements WHERE measurement_id=?)",m,true);}
 private int write(String sql,MeasurementModel m,boolean update) throws SQLException {
  try(Connection c=DatabaseConnection.getConnection();PreparedStatement s=c.prepareStatement(sql)){
   int i=1;if(!update)s.setInt(i++,m.customerId());for(var v:m.values()){if(v==null)s.setNull(i++,Types.DECIMAL);else s.setBigDecimal(i++,v);}s.setString(i++,m.notes());if(update){s.setInt(i++,m.id());s.setInt(i++,m.customerId());s.setInt(i,m.id());}return s.executeUpdate();
  }
 }
 public int delete(int id) throws SQLException {try(Connection c=DatabaseConnection.getConnection();PreparedStatement s=c.prepareStatement("DELETE FROM measurements WHERE measurement_id=?")){s.setInt(1,id);return s.executeUpdate();}}
}
