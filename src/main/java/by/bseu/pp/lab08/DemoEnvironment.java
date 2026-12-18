package by.bseu.pp.lab08;

import java.io.IOException;
import java.nio.file.*;
import java.sql.SQLException;
public final class DemoEnvironment {
    private DemoEnvironment(){}
    public static StockTransferService service() throws SQLException {
        try{Files.createDirectories(Path.of("data"));}catch(IOException ex){throw new SQLException("Не создать data",ex);}
        Database db=new Database("jdbc:h2:./data/lab08","sa","");
        DatabaseInitializer.initialize(db);
        return new StockTransferService(db,new JdbcWarehouseRepository(),new JdbcMovementRepository());
    }
    public static String state(StockTransferService service) throws SQLException {
        StringBuilder text=new StringBuilder();long total=0;
        for(Warehouse w:service.getWarehouses()){text.append(w.getId()).append('=').append(w.getQuantity()).append(' ');total+=w.getQuantity();}
        return text+"всего="+total;
    }
}
