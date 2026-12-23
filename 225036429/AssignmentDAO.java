package com.studymate.dao;

import com.studymate.config.DatabaseConnection;
import com.studymate.model.Assignment;
import java.sql.*;
import java.util.*;

public class AssignmentDAO {
    public List<Assignment> findAll() throws SQLException {
        List<Assignment> list=new ArrayList<>();
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement("SELECT * FROM assignments ORDER BY due_date"); ResultSet r=p.executeQuery()){
            while(r.next()){int sid=r.getInt("subject_id"); Integer subjectId=r.wasNull()?null:sid;
                list.add(new Assignment(r.getInt("id"),subjectId,r.getString("title"),r.getString("description"),r.getString("due_date"),r.getDouble("estimated_hours"),r.getString("priority"),r.getInt("completed")==1));}
        } return list;
    }
    public void save(Assignment a) throws SQLException {
        String insert="INSERT INTO assignments(subject_id,title,description,due_date,estimated_hours,priority,completed) VALUES(?,?,?,?,?,?,?)";
        String update="UPDATE assignments SET subject_id=?,title=?,description=?,due_date=?,estimated_hours=?,priority=?,completed=? WHERE id=?";
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement(a.getId()==0?insert:update)){
            if(a.getSubjectId()==null)p.setNull(1,Types.INTEGER);else p.setInt(1,a.getSubjectId());
            p.setString(2,a.getTitle());p.setString(3,a.getDescription());p.setString(4,a.getDueDate());
            p.setDouble(5,a.getEstimatedHours());p.setString(6,a.getPriority());p.setInt(7,a.isCompleted()?1:0);
            if(a.getId()!=0)p.setInt(8,a.getId());p.executeUpdate();
        }
    }
    public void delete(int id) throws SQLException {
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement("DELETE FROM assignments WHERE id=?")){p.setInt(1,id);p.executeUpdate();}
    }
    public void setCompleted(int id, boolean done) throws SQLException {
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement("UPDATE assignments SET completed=? WHERE id=?")){p.setInt(1,done?1:0);p.setInt(2,id);p.executeUpdate();}
    }
    public int count() throws SQLException {
        try(Connection c=DatabaseConnection.getConnection(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT COUNT(*) FROM assignments")){return r.next()?r.getInt(1):0;}
    }
    public int countCompleted() throws SQLException {
        try(Connection c=DatabaseConnection.getConnection(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT COUNT(*) FROM assignments WHERE completed=1")){return r.next()?r.getInt(1):0;}
    }
}
