package com.pharmacy.inventory.dto;

import java.math.BigDecimal;

public class InventorySummary {

    private long totalMedicines;
    private long totalUnits;
    private BigDecimal inventoryValue;
    private long lowStockCount;
    private long expiringSoonCount;

    public InventorySummary() {
    }

    public InventorySummary(long totalMedicines, long totalUnits, BigDecimal inventoryValue,
                            long lowStockCount, long expiringSoonCount) {
        this.totalMedicines = totalMedicines;
        this.totalUnits = totalUnits;
        this.inventoryValue = inventoryValue;
        this.lowStockCount = lowStockCount;
        this.expiringSoonCount = expiringSoonCount;
    }

    public long getTotalMedicines() {
        return totalMedicines;
    }

    public void setTotalMedicines(long totalMedicines) {
        this.totalMedicines = totalMedicines;
    }

    public long getTotalUnits() {
        return totalUnits;
    }

    public void setTotalUnits(long totalUnits) {
        this.totalUnits = totalUnits;
    }

    public BigDecimal getInventoryValue() {
        return inventoryValue;
    }

    public void setInventoryValue(BigDecimal inventoryValue) {
        this.inventoryValue = inventoryValue;
    }

    public long getLowStockCount() {
        return lowStockCount;
    }

    public void setLowStockCount(long lowStockCount) {
        this.lowStockCount = lowStockCount;
    }

    public long getExpiringSoonCount() {
        return expiringSoonCount;
    }

    public void setExpiringSoonCount(long expiringSoonCount) {
        this.expiringSoonCount = expiringSoonCount;
    }
}
