package hospital.model;

// data model for one medicine in the pharmacy stock
public class Medication {
    private final String medicationId;
    private String name;
    private String category;
    private int stock;
    private int reorderLevel;
    private double unitPrice;

    public Medication(String medicationId, String name, String category,
                      int stock, int reorderLevel, double unitPrice) {
        this.medicationId = medicationId;
        this.name = name;
        this.category = category;
        this.stock = stock;
        this.reorderLevel = reorderLevel;
        this.unitPrice = unitPrice;
    }

    public boolean isLowStock()   { return stock > 0 && stock <= reorderLevel; }
    public boolean isOutOfStock() { return stock <= 0; }

    public void addStock(int quantity) {
        if (quantity > 0) this.stock += quantity;
    }

    public void reduceStock(int quantity) {
        if (quantity > 0 && quantity <= stock) this.stock -= quantity;
    }

    public String getMedicationId() { return medicationId; }
    public String getName()         { return name; }
    public String getCategory()     { return category; }
    public int getStock()           { return stock; }
    public int getReorderLevel()    { return reorderLevel; }
    public double getUnitPrice()    { return unitPrice; }

    public void setName(String name)             { this.name = name; }
    public void setCategory(String category)     { this.category = category; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }
    public void setUnitPrice(double unitPrice)   { this.unitPrice = unitPrice; }

    @Override
    public boolean equals(Object o) {
        return o instanceof Medication m && medicationId.equals(m.medicationId);
    }

    @Override
    public int hashCode() { return medicationId.hashCode(); }
}
