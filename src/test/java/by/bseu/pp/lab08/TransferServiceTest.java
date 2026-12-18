package by.bseu.pp.lab08;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Path;
import java.sql.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;


class TransferServiceTest extends DbSupport {
    @Test void commitsAllThreeChanges()throws SQLException{
        Movement r=service.transfer(1,2,30,"T01");assertEquals(70,qty(1));assertEquals(50,qty(2));assertEquals(0,qty(3));
        assertEquals(120L,(long)qty(1)+qty(2)+qty(3));assertEquals(1,count());assertEquals(r.getId(),m.findAll(keeper).get(0).getId());
    }
    @Test void fullSourceTransfer()throws SQLException{service.transfer(1,3,100,"ALL");assertEquals(0,qty(1));assertEquals(100,qty(3));}
    @Test void reverseTransfer()throws SQLException{service.transfer(1,2,10,"A");service.transfer(2,1,10,"B");assertEquals(100,qty(1));assertEquals(20,qty(2));assertEquals(2,count());}
    @Test void unknownSource(){assertThrows(BusinessException.class,()->service.transfer(999,2,1,"A"));}
    @Test void unknownTarget()throws SQLException{assertThrows(BusinessException.class,()->service.transfer(1,999,1,"A"));initial();}
    @Test void sameWarehouse()throws SQLException{assertThrows(BusinessException.class,()->service.transfer(1,1,1,"A"));initial();}
    @Test void insufficientBalance()throws SQLException{assertThrows(BusinessException.class,()->service.transfer(3,1,1,"A"));initial();}
    @Test void targetOverflow()throws SQLException{setQuantity(2,Integer.MAX_VALUE);assertThrows(BusinessException.class,()->service.transfer(1,2,1,"A"));assertEquals(100,qty(1));assertEquals(Integer.MAX_VALUE,qty(2));assertEquals(0,count());}
    @Test void whitespaceAndFortyCharsKept()throws SQLException{String code=" "+"a".repeat(38)+" ";service.transfer(1,2,1,code);assertEquals(code,m.findAll(keeper).get(0).getOperationCode());}
    @ParameterizedTest @ValueSource(ints={0,-1}) void quantityValidation(int q){assertThrows(IllegalArgumentException.class,()->service.transfer(1,2,q,"A"));}
    @ParameterizedTest @ValueSource(strings={""," ","\t"}) void codeValidation(String code){assertThrows(IllegalArgumentException.class,()->service.transfer(1,2,1,code));}
    @Test void otherInvalidArguments(){
        assertThrows(IllegalArgumentException.class,()->service.transfer(0,2,1,"A"));assertThrows(IllegalArgumentException.class,()->service.transfer(1,-1,1,"A"));
        assertThrows(IllegalArgumentException.class,()->service.transfer(1,2,1,null));assertThrows(IllegalArgumentException.class,()->service.transfer(1,2,1,"x".repeat(41)));
    }
}
