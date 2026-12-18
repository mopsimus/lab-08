package by.bseu.pp.lab08;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public final class Database implements ConnectionProvider {
    private final String url;
    private final String user;
    private final String password;
    public Database(String url, String user, String password) {
        if (url == null || url.isBlank() || user == null || password == null)
            throw new IllegalArgumentException("Нужны JDBC URL, user и password");
        this.url = url; this.user = user; this.password = password;
    }
    /** Готовое подключение. Новый Connection закрывает вызывающий Service. */
    @Override public Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
