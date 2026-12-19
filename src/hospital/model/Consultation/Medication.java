package hospital.model.Consultation;

import hospital.exception.InsufficientStockException;

// data model for one medicine in the pharmacy inventory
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

    public boolean isLowStock() {
        return stock <= reorderLevel;
    }

    public boolean isOutOfStock() {
        return stock <= 0;
    }

    public void reduceStock(int quantity) throws InsufficientStockException {
        if (quantity <= 0) return;
        if (quantity > stock) {
            throw new InsufficientStockException(name, stock, quantity);
        }
        stock -= quantity;
    }

    public void addStock(int quantity) {
        if (quantity > 0) stock += quantity;
    }

    public String getMedicationId() {
        return medicationId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getStock() {
        return stock;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

}