package by.bseu.pp.lab08;

import java.sql.Connection;
/** Готовая валидация. Вызовы до TODO сохраняются. */
public final class Checks {
    private Checks(){}
    public static void id(long id){if(id<=0)throw new IllegalArgumentException("id должен быть > 0");}
    public static void quantity(int quantity){if(quantity<=0)throw new IllegalArgumentException("quantity должна быть > 0");}
    public static void code(String code){
        if(code==null||code.isBlank()||code.length()>40)
            throw new IllegalArgumentException("operationCode: непустой текст до 40 символов");
    }
    public static void connection(Connection c){if(c==null)throw new IllegalArgumentException("connection не задан");}
    public static void transfer(long source,long target,int quantity,String code){id(source);id(target);quantity(quantity);code(code);}
}
