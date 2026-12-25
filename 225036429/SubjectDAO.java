package com.studymate.dao;

import com.studymate.config.DatabaseConnection;
import com.studymate.model.Subject;
import java.sql.*;
import java.util.*;

public class SubjectDAO {
    public List<Subject> findAll() throws SQLException {
        List<Subject> list=new ArrayList<>();
        String q="SELECT * FROM subjects ORDER BY name";
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement(q); ResultSet r=p.executeQuery()){
            while(r.next()) list.add(new Subject(r.getInt("id"),r.getString("name"),r.getString("code"),r.getString("lecturer"),r.getString("color")));
        } return list;
    }
    public void save(Subject s) throws SQLException {
        if(s.getId()==0){
            try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement(
                    "INSERT INTO subjects(name,code,lecturer,color) VALUES(?,?,?,?)")){
                p.setString(1,s.getName());p.setString(2,s.getCode());p.setString(3,s.getLecturer());p.setString(4,s.getColor());p.executeUpdate();
            }
        } else {
            try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement(
                    "UPDATE subjects SET name=?,code=?,lecturer=?,color=? WHERE id=?")){
                p.setString(1,s.getName());p.setString(2,s.getCode());p.setString(3,s.getLecturer());p.setString(4,s.getColor());p.setInt(5,s.getId());p.executeUpdate();
            }
        }
    }
    public void delete(int id) throws SQLException {
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement("DELETE FROM subjects WHERE id=?")){
            p.setInt(1,id);p.executeUpdate();
        }
    }
    public int count() throws SQLException {
        try(Connection c=DatabaseConnection.getConnection(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT COUNT(*) FROM subjects")){return r.next()?r.getInt(1):0;}
    }
}
