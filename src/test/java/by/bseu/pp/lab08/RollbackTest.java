package by.bseu.pp.lab08;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Path;
import java.sql.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;


class RollbackTest extends DbSupport {
    @Test void realUniqueFailureAfterBothUpdates()throws SQLException{
        service.transfer(1,2,10,"DUP");assertThrows(SQLException.class,()->service.transfer(1,2,5,"DUP"));
        assertEquals(90,qty(1));assertEquals(30,qty(2));assertEquals(1,count());
    }
    @Test void sqlFailureInLastStepRollsBackBalances()throws SQLException{
        StockTransferService s=new StockTransferService(db,w,failMovement(null,new SQLException("last insert")));
        assertThrows(SQLException.class,()->s.transfer(1,2,10,"A"));initial();
    }
    @Test void runtimeFailureAlsoRollsBack()throws SQLException{
        IllegalStateException original=new IllegalStateException("last step");StockTransferService s=new StockTransferService(db,w,failMovement(original,null));
        assertSame(original,assertThrows(IllegalStateException.class,()->s.transfer(1,2,10,"A")));initial();
    }
    @Test void failureAfterActualInsertRollsBackHistoryToo()throws SQLException{
        MovementRepository failing=new MovementRepository(){
            public Movement insert(Connection c,String code,long a,long b,int q)throws SQLException{m.insert(c,code,a,b,q);throw new SQLException("after insert");}
            public List<Movement> findAll(Connection c)throws SQLException{return m.findAll(c);}
        };
        assertThrows(SQLException.class,()->new StockTransferService(db,w,failing).transfer(1,2,10,"A"));initial();
    }
    @Test void failedSecondUpdateRollsBackFirst()throws SQLException{
        WarehouseRepository failing=new WarehouseRepository(){
            public Optional<Warehouse> findById(Connection c,long id)throws SQLException{return w.findById(c,id);}
            public List<Warehouse> findAll(Connection c)throws SQLException{return w.findAll(c);}
            public boolean decrease(Connection c,long id,int q)throws SQLException{return w.decrease(c,id,q);}
            public boolean increase(Connection c,long id,int q){return false;}
        };
        assertThrows(BusinessException.class,()->new StockTransferService(db,failing,m).transfer(1,2,10,"A"));initial();
    }
    @Test void changesInvisibleUntilCommit()throws SQLException{
        MovementRepository observer=new MovementRepository(){
            public Movement insert(Connection c,String code,long a,long b,int q)throws SQLException{
                assertFalse(c.getAutoCommit());assertEquals(100,qty(1));assertEquals(20,qty(2));assertEquals(0,count());
                return m.insert(c,code,a,b,q);
            }
            public List<Movement> findAll(Connection c)throws SQLException{return m.findAll(c);}
        };
        new StockTransferService(db,w,observer).transfer(1,2,10,"A");assertEquals(90,qty(1));assertEquals(1,count());
    }
    @Test void nextOperationAfterRollbackWorks()throws SQLException{
        service.transfer(1,2,10,"A");assertThrows(SQLException.class,()->service.transfer(1,2,5,"A"));
        service.transfer(1,2,5,"B");assertEquals(85,qty(1));assertEquals(35,qty(2));assertEquals(2,count());
    }
}
