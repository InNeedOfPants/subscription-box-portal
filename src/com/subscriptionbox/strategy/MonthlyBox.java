package com.subscriptionbox.strategy;

import java.util.UUID;

public class MonthlyBox {
    private final UUID boxId;
    private double grossWeightGrams;
    private double totalVolumeCm3;
    private boolean ecoShippingOptIn;
    private IShippingCostStrategy shippingStrategy;

    public MonthlyBox(IShippingCostStrategy strategy) {
        this.boxId = UUID.randomUUID();
        this.ecoShippingOptIn = false;
        this.shippingStrategy = strategy;
    }

    public void setShippingStrategy(IShippingCostStrategy strategy) {
        this.shippingStrategy = strategy;
    }

    public void setEcoShippingOptIn(boolean ecoShippingOptIn) {
        this.ecoShippingOptIn = ecoShippingOptIn;
        recalculateStrategy();
    }

    public double calculateShippingFee() {
        return shippingStrategy.calculateCost(grossWeightGrams, totalVolumeCm3);
    }

    public void updatePhysicalMetrics(double weight, double volume) {
        this.grossWeightGrams = weight;
        this.totalVolumeCm3 = volume;
        recalculateStrategy();
    }

    private void recalculateStrategy() {
        if (ecoShippingOptIn) {
            setShippingStrategy(new EcoConsolidatedStrategy());
        } else if (grossWeightGrams > 2000.0 || totalVolumeCm3 > 8000.0) {
            setShippingStrategy(new LargeParcelStrategy());
        } else {
            setShippingStrategy(new StandardParcelStrategy());
        }
    }

    public String getCurrentStrategyName() {
        return shippingStrategy.getClass().getSimpleName();
    }

    public UUID getBoxId() { return boxId; }
    public double getGrossWeightGrams() { return grossWeightGrams; }
    public boolean isEcoShippingOptIn() { return ecoShippingOptIn; }
}
