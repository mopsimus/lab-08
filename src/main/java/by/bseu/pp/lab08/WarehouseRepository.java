package by.bseu.pp.lab08;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
/** Заимствованное соединение не открывать, не закрывать; commit/rollback не вызывать. */
public interface WarehouseRepository {
    Optional<Warehouse> findById(Connection connection,long id) throws SQLException;
    List<Warehouse> findAll(Connection connection) throws SQLException;
    boolean decrease(Connection connection,long id,int quantity) throws SQLException;
    boolean increase(Connection connection,long id,int quantity) throws SQLException;
}
