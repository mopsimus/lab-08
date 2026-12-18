package by.bseu.pp.lab08;

import java.sql.SQLException;
import java.util.UUID;
/** Готовая демонстрация. Возвращает переведённые 10 единиц обратной транзакцией.
 * История двух успешных перемещений сохраняется, старые данные не удаляются. */
public final class Application {
    private Application(){}
    public static void main(String[] args) {
        try {
            StockTransferService s=DemoEnvironment.service();
            String code="DEMO-"+UUID.randomUUID().toString().replace("-","");
            System.out.println("До: "+DemoEnvironment.state(s));
            int count=s.getMovements().size();
            s.transfer(1,2,10,code);
            String after=DemoEnvironment.state(s);
            System.out.println("После commit: "+after);
            try{s.transfer(1,2,5,code);}catch(SQLException ex){System.out.println("Ожидаемый отказ UNIQUE, SQLState="+ex.getSQLState());}
            System.out.println("После rollback: "+DemoEnvironment.state(s));
            System.out.println("Остатки сохранены после отказа: "+after.equals(DemoEnvironment.state(s)));
            try{s.transfer(3,1,1,"EMPTY-"+UUID.randomUUID().toString().replace("-",""));}
            catch(BusinessException ex){System.out.println("Бизнес-отказ: "+ex.getMessage());}
            s.transfer(2,1,10,"BACK-"+UUID.randomUUID().toString().replace("-",""));
            System.out.println("После обратного перевода: "+DemoEnvironment.state(s));
            System.out.println("Новых записей истории: "+(s.getMovements().size()-count));
        }catch(SQLException ex){System.out.println("Ошибка БД: "+ex.getMessage());}
        catch(BusinessException ex){System.out.println("Операция отклонена: "+ex.getMessage());}
    }
}
