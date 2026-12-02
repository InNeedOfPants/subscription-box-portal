package com.subscriptionbox.strategy;

public class LargeParcelStrategy implements IShippingCostStrategy {
    private static final double BASE_RATE = 5.99;
    private static final double OVERSIZE_FEE = 4.50;

    @Override
    public double calculateCost(double weightGrams, double volumeCm3) {
        double dimensionalWeight = volumeCm3 / 5000.0;
        return BASE_RATE + OVERSIZE_FEE + (dimensionalWeight * 0.50);
    }
}
