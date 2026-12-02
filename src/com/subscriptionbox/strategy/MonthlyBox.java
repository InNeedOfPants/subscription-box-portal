package com.subscriptionbox.strategy;

import java.util.UUID;

public class MonthlyBox {
    private final UUID boxId;
    private double grossWeightGrams;
    private double totalVolumeCm3;
    private IShippingCostStrategy shippingStrategy;

    public MonthlyBox(IShippingCostStrategy strategy) {
        this.boxId = UUID.randomUUID();
        this.shippingStrategy = strategy;
    }

    public void setShippingStrategy(IShippingCostStrategy strategy) {
        this.shippingStrategy = strategy; // Hot-swappable at runtime
    }

    public double calculateShippingFee() {
        return shippingStrategy.calculateCost(grossWeightGrams, totalVolumeCm3);
    }

    public void updatePhysicalMetrics(double weight, double volume) {
        this.grossWeightGrams = weight;
        this.totalVolumeCm3 = volume;
        // Dynamically upgrade to LargeParcelStrategy if limits exceeded
        if (weight > 2000.0 || volume > 8000.0) {
            setShippingStrategy(new LargeParcelStrategy());
        }
    }

    public String getCurrentStrategyName() {
        return shippingStrategy.getClass().getSimpleName();
    }

    public UUID getBoxId() { return boxId; }
    public double getGrossWeightGrams() { return grossWeightGrams; }
}
