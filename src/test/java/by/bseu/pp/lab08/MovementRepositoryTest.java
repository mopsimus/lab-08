package by.bseu.pp.lab08;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Path;
import java.sql.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;


class MovementRepositoryTest extends DbSupport {
    @Test void emptyHistory()throws SQLException{assertTrue(m.findAll(keeper).isEmpty());}
    @Test void insertsAllFieldsAndGeneratedKey()throws SQLException{
        Movement r=m.insert(keeper,"M01",1,2,10);assertTrue(r.getId()>0);assertEquals("M01",r.getOperationCode());
        assertEquals(1,r.getSourceId());assertEquals(2,r.getTargetId());assertEquals(10,r.getQuantity());assertEquals(1,count());
        Movement loaded=m.findAll(keeper).get(0);assertEquals(r.getId(),loaded.getId());assertEquals("M01",loaded.getOperationCode());
    }
    @Test void sortedGeneratedIds()throws SQLException{
        Movement a=m.insert(keeper,"A",1,2,1),b=m.insert(keeper,"B",2,1,2);
        assertTrue(b.getId()>a.getId());assertEquals(List.of(a.getId(),b.getId()),m.findAll(keeper).stream().map(Movement::getId).toList());
    }
    @Test void codeIsParameterNotSql()throws SQLException{
        String code="X'); DELETE FROM warehouses; --";m.insert(keeper,code,1,2,1);
        assertEquals(code,m.findAll(keeper).get(0).getOperationCode());assertEquals(3,w.findAll(keeper).size());
    }
    @Test void uniqueConstraintPropagates()throws SQLException{
        m.insert(keeper,"SAME",1,2,1);assertThrows(SQLException.class,()->m.insert(keeper,"SAME",1,2,2));assertEquals(1,count());
    }
    @Test void foreignKeyAndDifferentWarehousesEnforced(){
        assertThrows(SQLException.class,()->m.insert(keeper,"BAD1",999,2,1));assertThrows(SQLException.class,()->m.insert(keeper,"BAD2",1,1,1));
    }
    @Test void noCommitOrCloseByRepository()throws SQLException{
        keeper.setAutoCommit(false);m.insert(keeper,"R",1,2,1);m.findAll(keeper);
        assertFalse(keeper.getAutoCommit());assertFalse(keeper.isClosed());keeper.rollback();assertEquals(0,count());
    }
}
