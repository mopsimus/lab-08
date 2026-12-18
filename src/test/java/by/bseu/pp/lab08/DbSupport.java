package by.bseu.pp.lab08;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Path;
import java.sql.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;


abstract class DbSupport {
    Database db;Connection keeper;
    WarehouseRepository w=new JdbcWarehouseRepository();MovementRepository m=new JdbcMovementRepository();
    StockTransferService service;
    @BeforeEach void setup() throws SQLException {
        String url="jdbc:h2:mem:lab08_"+UUID.randomUUID();db=new Database(url,"sa","");
        keeper=DriverManager.getConnection(url,"sa","");DatabaseInitializer.initialize(db);
        service=new StockTransferService(db,w,m);
    }
    @AfterEach void close() throws SQLException{if(keeper!=null)keeper.close();}
    int qty(long id)throws SQLException {
        try(PreparedStatement ps=keeper.prepareStatement("SELECT quantity FROM warehouses WHERE id=?")){
            ps.setLong(1,id);try(ResultSet rs=ps.executeQuery()){rs.next();return rs.getInt(1);}
        }
    }
    int count()throws SQLException {try(Statement st=keeper.createStatement();ResultSet rs=st.executeQuery("SELECT COUNT(*) FROM movements")){rs.next();return rs.getInt(1);}}
    void setQuantity(long id,int value)throws SQLException {
        try(PreparedStatement ps=keeper.prepareStatement("UPDATE warehouses SET quantity=? WHERE id=?")){ps.setInt(1,value);ps.setLong(2,id);ps.executeUpdate();}
    }
    void initial()throws SQLException{assertEquals(100,qty(1));assertEquals(20,qty(2));assertEquals(0,qty(3));assertEquals(0,count());}
    MovementRepository failMovement(RuntimeException runtime,SQLException sql){
        return new MovementRepository(){
            public Movement insert(Connection c,String code,long s,long t,int q)throws SQLException{
                if(runtime!=null)throw runtime;throw sql;
            }
            public List<Movement> findAll(Connection c)throws SQLException{return m.findAll(c);}
        };
    }
}
