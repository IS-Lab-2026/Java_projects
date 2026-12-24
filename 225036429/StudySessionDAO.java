package com.studymate.dao;

import com.studymate.config.DatabaseConnection;
import com.studymate.model.StudySession;
import java.sql.*;
import java.util.*;

public class StudySessionDAO {
    public List<StudySession> findAll() throws SQLException {
        List<StudySession> list=new ArrayList<>();
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement("SELECT * FROM study_sessions ORDER BY session_date,start_time"); ResultSet r=p.executeQuery()){
            while(r.next()){int aid=r.getInt("assignment_id");Integer assignmentId=r.wasNull()?null:aid;
                list.add(new StudySession(r.getInt("id"),assignmentId,r.getString("title"),r.getString("session_date"),r.getString("start_time"),r.getString("end_time"),r.getInt("completed")==1));}
        } return list;
    }
    public void add(StudySession s) throws SQLException {
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement(
            "INSERT INTO study_sessions(assignment_id,title,session_date,start_time,end_time,completed) VALUES(?,?,?,?,?,?)")){
            if(s.getAssignmentId()==null)p.setNull(1,Types.INTEGER);else p.setInt(1,s.getAssignmentId());
            p.setString(2,s.getTitle());p.setString(3,s.getDate());p.setString(4,s.getStartTime());p.setString(5,s.getEndTime());p.setInt(6,s.isCompleted()?1:0);p.executeUpdate();
        }
    }
    public void clearGenerated() throws SQLException {
        try(Connection c=DatabaseConnection.getConnection(); Statement s=c.createStatement()){s.executeUpdate("DELETE FROM study_sessions WHERE completed=0");}
    }
    public void delete(int id) throws SQLException {
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement("DELETE FROM study_sessions WHERE id=?")){p.setInt(1,id);p.executeUpdate();}
    }
}
