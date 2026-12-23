
package com.smartbiz.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {
    private static final String URL="jdbc:mysql://localhost:3306/smartbiz_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER="root";
    private static final String PASSWORD="";
    private DBConnection(){}
    static {
        try { Class.forName("com.mysql.cj.jdbc.Driver"); }
        catch (ClassNotFoundException ex) { throw new ExceptionInInitializerError("MySQL Connector/J is missing from the project libraries."); }
    }
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL,USER,PASSWORD);
    }
    public static void testConnection() throws SQLException {
        try(Connection c=getConnection()){ if(!c.isValid(3)) throw new SQLException("Connection validation failed."); }
    }
}
