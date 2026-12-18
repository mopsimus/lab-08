package by.bseu.pp.lab08;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
/** Бизнес-правила и граница транзакции. SQL находится только в JDBC-репозиториях. */
public final class StockTransferService {
    private final ConnectionProvider provider;
    private final WarehouseRepository warehouses;
    private final MovementRepository movements;
    public StockTransferService(ConnectionProvider provider,WarehouseRepository warehouses,MovementRepository movements) {
        if(provider==null||warehouses==null||movements==null)throw new IllegalArgumentException("Зависимости не заданы");
        this.provider=provider;this.warehouses=warehouses;this.movements=movements;
    }
    /** TODO 7. Разные склады; достаточный остаток источника; результат назначения не больше int MAX. */
    void validateTransfer(Warehouse source,Warehouse target,int quantity) {
        if (source.getId() == target.getId()) {
            throw new BusinessException("Склады отправления и назначения должны различаться");
        }
        if (source.getQuantity() < quantity) {
            throw new BusinessException("На складе отправления недостаточно товара");
        }
        if ((long) target.getQuantity() + quantity > Integer.MAX_VALUE) {
            throw new BusinessException("Переполнение остатка на складе назначения");
        }
    }
    /** TODO 8. Одна транзакция: прочитать, проверить, уменьшить, увеличить, записать историю, commit.
     * Любая SQLException/RuntimeException до завершения commit: rollback и повторное выбрасывание.
     * Ошибку rollback добавить через addSuppressed; Connection закрывает Service. */
    public Movement transfer(long sourceId,long targetId,int quantity,String operationCode) throws SQLException {
        Checks.transfer(sourceId,targetId,quantity,operationCode);
        try (Connection connection = provider.openConnection()) {
            connection.setAutoCommit(false);
            try {
                Warehouse source = warehouses.findById(connection, sourceId)
                        .orElseThrow(() -> new BusinessException("Не найден склад отправления: " + sourceId));
                Warehouse target = warehouses.findById(connection, targetId)
                        .orElseThrow(() -> new BusinessException("Не найден склад назначения: " + targetId));
                validateTransfer(source, target, quantity);
                if (!warehouses.decrease(connection, sourceId, quantity)) {
                    throw new BusinessException("Не удалось списать товар со склада отправления");
                }
                if (!warehouses.increase(connection, targetId, quantity)) {
                    throw new BusinessException("Не удалось зачислить товар на склад назначения");
                }
                Movement movement = movements.insert(connection, operationCode, sourceId, targetId, quantity);
                connection.commit();
                return movement;
            } catch (SQLException | RuntimeException ex) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    ex.addSuppressed(rollbackError);
                }
                throw ex;
            }
        }
    }
    /** Готовые операции просмотра. Они также открывают и закрывают соединение в Service. */
    public List<Warehouse> getWarehouses() throws SQLException {
        try(Connection connection=provider.openConnection()){return warehouses.findAll(connection);}
    }
    public List<Movement> getMovements() throws SQLException {
        try(Connection connection=provider.openConnection()){return movements.findAll(connection);}
    }
}
