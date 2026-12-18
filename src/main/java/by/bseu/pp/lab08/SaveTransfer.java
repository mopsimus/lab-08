package by.bseu.pp.lab08;

import java.sql.SQLException;
import java.util.UUID;
/** Оставляет результат commit в файловой БД. Запускайте ShowState отдельно после завершения. */
public final class SaveTransfer {
    private SaveTransfer(){}
    public static void main(String[] args) {
        try {
            StockTransferService s=DemoEnvironment.service();
            s.transfer(1,2,1,"SAVE-"+UUID.randomUUID().toString().replace("-",""));
            System.out.println("Сохранено: "+DemoEnvironment.state(s));
        }catch(SQLException|BusinessException ex){System.out.println("Операция отклонена: "+ex.getMessage());}
    }
}
