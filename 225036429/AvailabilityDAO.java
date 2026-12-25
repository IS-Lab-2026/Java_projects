package com.studymate.dao;

import com.studymate.config.DatabaseConnection;
import com.studymate.model.Availability;
import java.sql.*;
import java.util.*;

public class AvailabilityDAO {
    public List<Availability> findAll() throws SQLException {
        List<Availability> list=new ArrayList<>();
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement("SELECT * FROM availability ORDER BY date,start_time"); ResultSet r=p.executeQuery()){
            while(r.next()) list.add(new Availability(r.getInt("id"),r.getString("label"),r.getString("date"),r.getString("start_time"),r.getString("end_time"),r.getString("kind"),r.getString("notes")));
        } return list;
    }
    public void save(Availability a) throws SQLException {
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement(
            "INSERT INTO availability(label,date,start_time,end_time,kind,notes) VALUES(?,?,?,?,?,?)")){
            p.setString(1,a.getLabel());p.setString(2,a.getDate());p.setString(3,a.getStartTime());p.setString(4,a.getEndTime());p.setString(5,a.getKind());p.setString(6,a.getNotes());p.executeUpdate();
        }
    }
    public void delete(int id) throws SQLException {
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement("DELETE FROM availability WHERE id=?")){p.setInt(1,id);p.executeUpdate();}
    }
}
