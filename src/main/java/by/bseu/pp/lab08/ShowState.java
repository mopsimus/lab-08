package by.bseu.pp.lab08;

import java.sql.SQLException;
public final class ShowState {
    private ShowState(){}
    public static void main(String[] args) {
        try {
            StockTransferService s=DemoEnvironment.service();
            System.out.println(DemoEnvironment.state(s));
            System.out.println("История: "+s.getMovements().size());
        }catch(SQLException ex){System.out.println("Ошибка БД: "+ex.getMessage());}
    }
}
