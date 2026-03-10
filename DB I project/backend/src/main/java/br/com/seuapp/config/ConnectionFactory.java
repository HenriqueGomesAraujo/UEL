package br.com.seuapp.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory
{
    private static final String URL = "jdbc:postgresql://sicm.dc.uel.br:5432/henrique";
    private static final String USER = "henrique";
    private static final String PASSWORD = "26112005";

    public static Connection getConnection() throws SQLException
    {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
