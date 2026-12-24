
package com.smartbiz.dao;

import com.smartbiz.db.DBConnection;
import com.smartbiz.model.Category;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {
    public List<Category> findAll() throws SQLException {
        List<Category> list=new ArrayList<Category>();
        String sql="SELECT category_id,category_name,transaction_type FROM categories ORDER BY transaction_type,category_name";
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql); ResultSet r=p.executeQuery()){
            while(r.next()) list.add(new Category(r.getInt(1),r.getString(2),r.getString(3)));
        }
        return list;
    }
    public List<Category> findByType(String type) throws SQLException {
        List<Category> list=new ArrayList<Category>();
        String sql="SELECT category_id,category_name,transaction_type FROM categories WHERE (?='ALL' OR transaction_type=?) ORDER BY category_name";
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql)){
            p.setString(1,type); p.setString(2,type);
            try(ResultSet r=p.executeQuery()){while(r.next()) list.add(new Category(r.getInt(1),r.getString(2),r.getString(3)));}
        }
        return list;
    }
}
