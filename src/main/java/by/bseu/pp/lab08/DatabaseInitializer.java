package by.bseu.pp.lab08;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
/** Готовые статические SQL-ресурсы. Существующие остатки и история не сбрасываются. */
public final class DatabaseInitializer {
    private DatabaseInitializer(){}
    public static void initialize(ConnectionProvider provider) throws SQLException {
        try(Connection c=provider.openConnection();Statement s=c.createStatement()) {
            for(String name:new String[]{"schema.sql","seed.sql"}) {
                for(String sql:load(name).split(";"))if(!sql.isBlank())s.execute(sql);
            }
        }
    }
    private static String load(String name) throws SQLException {
        try(InputStream stream=DatabaseInitializer.class.getResourceAsStream("/"+name)) {
            if(stream==null)throw new SQLException("Не найден "+name);
            return new String(stream.readAllBytes(),StandardCharsets.UTF_8);
        }catch(IOException ex){throw new SQLException("Ошибка чтения "+name,ex);}
    }
}
