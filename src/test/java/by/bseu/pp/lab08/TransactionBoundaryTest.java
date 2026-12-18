package by.bseu.pp.lab08;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Path;
import java.sql.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;


class TransactionBoundaryTest extends DbSupport {
    @Test void oneConnectionOneCommitAndClosed()throws SQLException{
        JdbcTrace trace=new JdbcTrace(db);new StockTransferService(trace,w,m).transfer(1,2,10,"A");
        assertEquals(1,trace.opens);assertEquals(1,trace.commits);assertEquals(0,trace.rollbacks);assertEquals(0,trace.plain);trace.closed();
    }
    @Test void oneRollbackNoCommitOnSqlFailure()throws SQLException{
        m.insert(keeper,"DUP",1,2,1);JdbcTrace trace=new JdbcTrace(db);
        assertThrows(SQLException.class,()->new StockTransferService(trace,w,m).transfer(1,2,10,"DUP"));
        assertEquals(1,trace.opens);assertEquals(0,trace.commits);assertEquals(1,trace.rollbacks);trace.closed();
        assertEquals(100,qty(1));assertEquals(20,qty(2));
    }
    @Test void rollbackOnBusinessFailure()throws SQLException{
        JdbcTrace trace=new JdbcTrace(db);assertThrows(BusinessException.class,()->new StockTransferService(trace,w,m).transfer(1,1,1,"A"));
        assertEquals(0,trace.commits);assertEquals(1,trace.rollbacks);trace.closed();initial();
    }
    @Test void noConnectionForInvalidInput()throws SQLException{
        JdbcTrace trace=new JdbcTrace(db);assertThrows(IllegalArgumentException.class,()->new StockTransferService(trace,w,m).transfer(1,2,0,"A"));assertEquals(0,trace.opens);
    }
    @Test void commitFailureBeforeExecutionRollsBack()throws SQLException{
        JdbcTrace trace=new JdbcTrace(db);trace.failCommit=true;assertThrows(SQLException.class,()->new StockTransferService(trace,w,m).transfer(1,2,10,"A"));
        assertEquals(1,trace.rollbacks);trace.closed();initial();
    }
    @Test void rollbackFailureDoesNotMaskOriginal()throws SQLException{
        JdbcTrace trace=new JdbcTrace(db);trace.failRollback=true;
        SQLException original=new SQLException("original");
        SQLException thrown=assertThrows(SQLException.class,()->new StockTransferService(trace,w,failMovement(null,original)).transfer(1,2,10,"A"));
        assertSame(original,thrown);assertEquals(1,thrown.getSuppressed().length);assertEquals("rollback failed",thrown.getSuppressed()[0].getMessage());trace.closed();
    }
    @Test void repositoriesReuseExactlyPassedConnection()throws SQLException{
        List<Connection> seen=new ArrayList<>();
        WarehouseRepository observed=new WarehouseRepository(){
            public Optional<Warehouse> findById(Connection c,long id)throws SQLException{seen.add(c);return w.findById(c,id);}
            public List<Warehouse> findAll(Connection c)throws SQLException{return w.findAll(c);}
            public boolean decrease(Connection c,long id,int q)throws SQLException{seen.add(c);return w.decrease(c,id,q);}
            public boolean increase(Connection c,long id,int q)throws SQLException{seen.add(c);return w.increase(c,id,q);}
        };
        MovementRepository observedM=new MovementRepository(){
            public Movement insert(Connection c,String code,long a,long b,int q)throws SQLException{seen.add(c);return m.insert(c,code,a,b,q);}
            public List<Movement> findAll(Connection c)throws SQLException{return m.findAll(c);}
        };
        new StockTransferService(db,observed,observedM).transfer(1,2,10,"A");assertEquals(5,seen.size());
        for(Connection c:seen)assertSame(seen.get(0),c);
    }
}
