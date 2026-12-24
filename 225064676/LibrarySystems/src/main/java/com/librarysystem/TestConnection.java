package com.librarysystem;

import com.librarysystem.database.DBconnection;
import java.sql.Connection;

public class TestConnection {

    public static void main(String[] args) {

        Connection con = DBconnection.getConnection();

        if (con != null) {
            System.out.println("Database connected successfully!");
        } else {
            System.out.println("Connection failed!");
        }
    }
}