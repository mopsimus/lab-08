package by.bseu.pp.lab08;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Path;
import java.sql.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;


class BusinessRulesTest extends DbSupport {
    @Test void validPair(){assertDoesNotThrow(()->service.validateTransfer(new Warehouse(1,"A",10),new Warehouse(2,"B",20),5));}
    @Test void differentWarehousesRequired(){assertThrows(BusinessException.class,()->service.validateTransfer(new Warehouse(1,"A",10),new Warehouse(1,"A",10),1));}
    @Test void enoughAtExactBoundary(){assertDoesNotThrow(()->service.validateTransfer(new Warehouse(1,"A",10),new Warehouse(2,"B",0),10));}
    @Test void insufficient(){assertThrows(BusinessException.class,()->service.validateTransfer(new Warehouse(1,"A",1),new Warehouse(2,"B",0),2));}
    @Test void capacityGuardUsesWideArithmetic(){assertThrows(BusinessException.class,()->service.validateTransfer(new Warehouse(1,"A",10),new Warehouse(2,"B",Integer.MAX_VALUE),1));}
    @Test void exactMaxAllowed(){assertDoesNotThrow(()->service.validateTransfer(new Warehouse(1,"A",1),new Warehouse(2,"B",Integer.MAX_VALUE-1),1));}
}
