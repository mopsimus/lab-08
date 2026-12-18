package by.bseu.pp.lab08;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Path;
import java.sql.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;


final class JdbcTrace implements ConnectionProvider {
    final ConnectionProvider delegate;int opens,commits,rollbacks,plain;
    boolean failCommit,failRollback;
    final List<Object> resources=new ArrayList<>();final List<String> sql=new ArrayList<>();
    JdbcTrace(ConnectionProvider delegate){this.delegate=delegate;}
    public Connection openConnection()throws SQLException{opens++;return wrap(delegate.openConnection(),Connection.class);}
    @SuppressWarnings("unchecked") <T>T wrap(T target,Class<T> type){
        resources.add(target);
        return (T)java.lang.reflect.Proxy.newProxyInstance(type.getClassLoader(),new Class<?>[]{type},(proxy,method,args)->{
            String name=method.getName();
            if(type==Connection.class){
                if(name.equals("commit")){commits++;if(failCommit)throw new SQLException("commit failed before execution");}
                if(name.equals("rollback")){rollbacks++;if(failRollback)throw new SQLException("rollback failed");}
                if(name.equals("prepareStatement"))sql.add((String)args[0]);
                if(name.equals("createStatement"))plain++;
            }
            try{
                Object result=method.invoke(target,args);
                if(result instanceof PreparedStatement ps)return wrap(ps,PreparedStatement.class);
                if(result instanceof ResultSet rs)return wrap(rs,ResultSet.class);
                return result;
            }catch(java.lang.reflect.InvocationTargetException ex){throw ex.getCause();}
        });
    }
    void closed()throws SQLException{
        for(Object r:resources){if(r instanceof Connection c)assertTrue(c.isClosed());else if(r instanceof PreparedStatement s)assertTrue(s.isClosed());else if(r instanceof ResultSet rs)assertTrue(rs.isClosed());}
    }
}
