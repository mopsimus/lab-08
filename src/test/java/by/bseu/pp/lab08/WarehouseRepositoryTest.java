package by.bseu.pp.lab08;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Path;
import java.sql.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;


class WarehouseRepositoryTest extends DbSupport {
    @Test void findsRealRowAndMissing()throws SQLException{
        Warehouse a=w.findById(keeper,1).orElseThrow();assertEquals("Основной",a.getName());assertEquals(100,a.getQuantity());
        assertTrue(w.findById(keeper,999).isEmpty());assertFalse(keeper.isClosed());
    }
    @Test void findAllSortedAndCurrent()throws SQLException{
        setQuantity(2,25);List<Warehouse> rows=w.findAll(keeper);
        assertEquals(List.of(1L,2L,3L),rows.stream().map(Warehouse::getId).toList());assertEquals(25,rows.get(1).getQuantity());
    }
    @Test void decreasesOnlyTarget()throws SQLException{assertTrue(w.decrease(keeper,1,30));assertEquals(70,qty(1));assertEquals(20,qty(2));}
    @Test void exactBalanceAllowed()throws SQLException{assertTrue(w.decrease(keeper,1,100));assertEquals(0,qty(1));}
    @Test void insufficientIsFalse()throws SQLException{assertFalse(w.decrease(keeper,1,101));assertEquals(100,qty(1));}
    @Test void unknownWarehouseFalse()throws SQLException{assertFalse(w.decrease(keeper,999,1));assertFalse(w.increase(keeper,999,1));}
    @Test void increaseOnlyTarget()throws SQLException{assertTrue(w.increase(keeper,2,10));assertEquals(30,qty(2));assertEquals(100,qty(1));}
    @Test void noIntegerOverflow()throws SQLException{setQuantity(2,Integer.MAX_VALUE);assertFalse(w.increase(keeper,2,1));assertEquals(Integer.MAX_VALUE,qty(2));}
    @Test void maxBoundaryAllowed()throws SQLException{setQuantity(2,Integer.MAX_VALUE-1);assertTrue(w.increase(keeper,2,1));assertEquals(Integer.MAX_VALUE,qty(2));}
    @Test void borrowedConnectionAndTransactionRemainOwnedByCaller()throws SQLException{
        keeper.setAutoCommit(false);w.decrease(keeper,1,10);w.increase(keeper,2,10);
        w.findById(keeper,1);w.findAll(keeper);assertFalse(keeper.isClosed());assertFalse(keeper.getAutoCommit());
        keeper.rollback();assertEquals(100,qty(1));assertEquals(20,qty(2));
    }
    @ParameterizedTest @ValueSource(ints={0,-1}) void rejectsInvalidQuantity(int q){
        assertThrows(IllegalArgumentException.class,()->w.decrease(keeper,1,q));assertThrows(IllegalArgumentException.class,()->w.increase(keeper,1,q));
    }
}
