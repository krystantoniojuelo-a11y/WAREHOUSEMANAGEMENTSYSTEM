package com.mycompany.lbcwarehousemanagementsystem.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySqlConnect {

    public static Connection getConnection() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/WarehouseManagementSystem";
        String user = "root";
        String password = "";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            throw new SQLException("MySQL driver not found.");
        }

        return DriverManager.getConnection(url, user, password);
    }
}
