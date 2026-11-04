package isp.operating.system;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Koneksi database. Pengaturan dibaca dari file db.properties di folder project
 * (tidak ikut git, contohnya db.properties.example) supaya password database
 * tiap anggota tim tidak saling menimpa lewat commit.
 */
public class Koneksi {
    private static final String CONFIG_FILE = "db.properties";
    private static final Properties CONFIG = loadConfig();

    private static Properties loadConfig() {
        Properties config = new Properties();
        try (InputStream input = new FileInputStream(CONFIG_FILE)) {
            config.load(input);
        } catch (IOException e) {
            // File ini opsional: tanpa db.properties dipakai nilai default di bawah.
        }
        return config;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            CONFIG.getProperty("db.url", "jdbc:mysql://localhost:3306/isp_db"),
            CONFIG.getProperty("db.user", "root"),
            CONFIG.getProperty("db.password", "")
        );
    }

}
