package com.subscriptionbox.strategy;

public interface IShippingCostStrategy {
    double calculateCost(double weightGrams, double volumeCm3);
}
