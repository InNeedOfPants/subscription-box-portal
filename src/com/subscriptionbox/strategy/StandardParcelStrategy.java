package com.subscriptionbox.strategy;

public class StandardParcelStrategy implements IShippingCostStrategy {
    private static final double BASE_RATE = 5.99;

    @Override
    public double calculateCost(double weightGrams, double volumeCm3) {
        return BASE_RATE;
    }
}
