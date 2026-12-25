package com.mycompany.studentgrademanager.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String HOST = "gateway01.ap-northeast-1.prod.aws.tidbcloud.com";
    private static final String PORT = "4000";
    private static final String DATABASE = "university";
    private static final String USER = "3zQLXjGQJruVeBq.root";
    private static final String PASSWORD = "M4UCDTWnDAwE44fW";

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE + "?sslMode=REQUIRED";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}