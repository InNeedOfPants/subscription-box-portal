package com.subscriptionbox.strategy;

public class EcoConsolidatedStrategy implements IShippingCostStrategy {
    @Override
    public double calculateCost(double weightGrams, double volumeCm3) {
        return 0.00; // Shipping fee waived for consolidated carbon reduction
    }
}
