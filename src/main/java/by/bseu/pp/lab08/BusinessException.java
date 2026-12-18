package by.bseu.pp.lab08;

/** Допустимые по формату данные нарушают правило предметной области. */
public class BusinessException extends IllegalStateException {
    public BusinessException(String message){super(message);}
}
