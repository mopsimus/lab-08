package by.bseu.pp.lab08;

/** Остаток одного и того же учебного товара на складе. Готовая неизменяемая модель. */
public final class Warehouse {
    private final long id;
    private final String name;
    private final int quantity;
    public Warehouse(long id, String name, int quantity) {
        this.id=id; this.name=name; this.quantity=quantity;
    }
    public long getId(){return id;}
    public String getName(){return name;}
    public int getQuantity(){return quantity;}
}
