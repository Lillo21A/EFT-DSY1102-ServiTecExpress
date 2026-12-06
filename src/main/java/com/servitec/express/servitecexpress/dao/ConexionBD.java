package com.servitec.express.servitecexpress.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Centraliza las credenciales de conexión a MySQL en XAMPP (IE 3.2.2)
public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/servitec_express?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // En XAMPP por defecto viene vacío

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void cerrarConexion(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar conexión BD: " + e.getMessage());
            }
        }
    }
}
