package by.bseu.pp.lab08;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
/** История перемещений; данные SQL-операций, без управления транзакцией. */
public interface MovementRepository {
    Movement insert(Connection connection,String code,long sourceId,long targetId,int quantity) throws SQLException;
    List<Movement> findAll(Connection connection) throws SQLException;
}
