package com.example.shoesapp;

import java.sql.*;

public class DBHandler {

    private Connection connection;

    public void DBConnection() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
            String url = "jdbc:postgresql://localhost:5432/32DB";
            String user = "postgres";
            String password = "2779";
            connection = DriverManager.getConnection(url, user, password);
        } catch (Exception e) {
            System.out.println(e);
            e.printStackTrace();
        }
    }

    public ResultSet executeQuery(String query) throws SQLException {
        if (connection == null || connection.isClosed()) {
            System.out.println("Connection is not available");
            return null;
        }

        PreparedStatement stmt = connection.prepareStatement(query);
        return stmt.executeQuery();
    }

    // добавлено не из практики
    public int executeUpdate(String query) throws SQLException, ClassNotFoundException {
        /*DBConnection();
        Statement statement = getDbConnection().createStatement();
        return statement.executeUpdate(query);*/

        if (connection == null || connection.isClosed()) {
            DBConnection();
        }
        Statement statement = connection.createStatement();
        return statement.executeUpdate(query);
    }

    //private Connection dbConnection;

    public Connection getDbConnection() {
        return connection;
    }
    //
}