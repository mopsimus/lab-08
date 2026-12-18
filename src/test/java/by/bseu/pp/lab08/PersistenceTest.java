package by.bseu.pp.lab08;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Path;
import java.sql.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;


class PersistenceTest {
    @TempDir Path folder;
    @Test void committedChangesSurviveNewConnectionAndInitialization()throws SQLException{
        String url="jdbc:h2:"+folder.resolve("stock").toAbsolutePath();Database a=new Database(url,"sa","");
        DatabaseInitializer.initialize(a);new StockTransferService(a,new JdbcWarehouseRepository(),new JdbcMovementRepository()).transfer(1,2,10,"A");
        Database b=new Database(url,"sa","");DatabaseInitializer.initialize(b);
        StockTransferService s=new StockTransferService(b,new JdbcWarehouseRepository(),new JdbcMovementRepository());
        assertEquals(90,s.getWarehouses().get(0).getQuantity());assertEquals(30,s.getWarehouses().get(1).getQuantity());assertEquals(1,s.getMovements().size());
    }
}
