package by.bseu.pp.lab08;
import org.junit.jupiter.api.Test;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;
class RepositoryResourcesTest extends DbSupport {
    private void statementsClosed(JdbcTrace trace)throws SQLException {
        for(Object r:trace.resources){
            if(r instanceof PreparedStatement s)assertTrue(s.isClosed(),"Repository must close its statement");
            if(r instanceof ResultSet rs)assertTrue(rs.isClosed(),"Repository must close its result set");
        }
        assertFalse(keeper.isClosed(),"Borrowed connection must remain open");
        assertEquals(0,trace.commits);assertEquals(0,trace.rollbacks);assertEquals(0,trace.plain);
    }
    @Test void readResourcesClosedButConnectionNot()throws SQLException {
        JdbcTrace trace=new JdbcTrace(db);Connection c=trace.wrap(keeper,Connection.class);
        w.findById(c,1);w.findById(c,999);w.findAll(c);m.findAll(c);statementsClosed(trace);
    }
    @Test void writeResourcesClosedIncludingGeneratedKeys()throws SQLException {
        JdbcTrace trace=new JdbcTrace(db);Connection c=trace.wrap(keeper,Connection.class);
        keeper.setAutoCommit(false);w.decrease(c,1,1);w.increase(c,2,1);m.insert(c,"A",1,2,1);
        statementsClosed(trace);assertFalse(keeper.getAutoCommit());keeper.rollback();initial();
    }
    @Test void failureClosesStatementButNotConnection()throws SQLException {
        JdbcTrace trace=new JdbcTrace(db);Connection c=trace.wrap(keeper,Connection.class);
        m.insert(c,"DUP",1,2,1);assertThrows(SQLException.class,()->m.insert(c,"DUP",1,2,1));statementsClosed(trace);
    }
}
