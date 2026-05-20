package MonitorParkir;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class koneksi {

    public static Connection getConnection() {
        Connection conn = null;
        try {
            // Load driver MySQL (JDK 11 pakai com.mysql.cj.jdbc.Driver)
            Class.forName("com.mysql.cj.jdbc.Driver");

            // URL koneksi ke database projectparkir port 3307
            String url = "jdbc:mysql://localhost:3307/projectparkir?useSSL=false&serverTimezone=UTC";
            String user = "root";
            String pass = ""; // sesuaikan kalau ada password

            conn = DriverManager.getConnection(url, user, pass);

            System.out.println("Koneksi database berhasil");

        } catch (ClassNotFoundException | SQLException e) {
            JOptionPane.showMessageDialog(null, "Koneksi database gagal: " + e.getMessage());
            System.err.println("Error koneksi: " + e.getMessage());
        }
        return conn;
    }
}