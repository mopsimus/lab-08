package by.bseu.pp.lab08;

/** Запись успешно зафиксированного перемещения. */
public final class Movement {
    private final long id;
    private final String operationCode;
    private final long sourceId;
    private final long targetId;
    private final int quantity;
    public Movement(long id,String operationCode,long sourceId,long targetId,int quantity) {
        this.id=id;this.operationCode=operationCode;this.sourceId=sourceId;this.targetId=targetId;this.quantity=quantity;
    }
    public long getId(){return id;}
    public String getOperationCode(){return operationCode;}
    public long getSourceId(){return sourceId;}
    public long getTargetId(){return targetId;}
    public int getQuantity(){return quantity;}
}
