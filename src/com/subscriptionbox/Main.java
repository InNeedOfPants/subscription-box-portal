package com.subscriptionbox;

import com.subscriptionbox.state.*;
import com.subscriptionbox.strategy.*;
import com.subscriptionbox.observer.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("===============================================================");
        System.out.println("  CS251: SUBSCRIPTION BOX PORTAL - DESIGN PATTERNS RUNNER      ");
        System.out.println("===============================================================\n");

        
        
        
        System.out.println(">>> 1. TESTING STATE PATTERN (FR-02, FR-03)");
        SubscriptionInstance subscription = new SubscriptionInstance();
        System.out.println("Initial State: " + subscription.getCurrentStateName());
        System.out.println("Can subscriber customize box? " + subscription.canCustomize());

        System.out.println("\nAction: Pausing subscription for 2 months...");
        subscription.pause(2);
        System.out.println("Current State: " + subscription.getCurrentStateName());
        System.out.println("Can subscriber customize box while paused? " + subscription.canCustomize());

        System.out.println("\nAction: Resuming subscription...");
        subscription.resume();
        System.out.println("Current State: " + subscription.getCurrentStateName());

        System.out.println("\nAction: Simulating Payment Failures (Automated Retry Loop)...");
        subscription.handlePaymentFailure(); 
        System.out.println("State: " + subscription.getCurrentStateName());
        subscription.handlePaymentFailure(); 
        subscription.handlePaymentFailure(); 
        subscription.handlePaymentFailure(); 
        System.out.println("Final State after retry exhaustion: " + subscription.getCurrentStateName());

        
        
        
        System.out.println("\n>>> 2. TESTING STRATEGY PATTERN (FR-13, FR-20, FR-29)");
        MonthlyBox box = new MonthlyBox(new StandardParcelStrategy());
        box.updatePhysicalMetrics(1450.0, 3200.0); 
        System.out.println("Initial Box Strategy: " + box.getCurrentStrategyName());
        System.out.printf("Standard Parcel Shipping Fee: $%.2f%n", box.calculateShippingFee());

        System.out.println("\nAction: User swaps heavy items (Weight becomes 2600g > 2000g threshold)...");
        box.updatePhysicalMetrics(2600.0, 9200.0); 
        System.out.println("Active Box Strategy: " + box.getCurrentStrategyName());
        System.out.printf("Large Parcel Shipping Fee: $%.2f%n", box.calculateShippingFee());

        System.out.println("\nAction: User selects Eco-Consolidated Shipping Toggle (FR-29)...");
        box.setEcoShippingOptIn(true);
        System.out.println("Active Box Strategy: " + box.getCurrentStrategyName());
        System.out.printf("Consolidated Eco-Shipping Fee: $%.2f%n", box.calculateShippingFee());

        
        

        System.out.println("\n>>> 3. TESTING OBSERVER PATTERN (FR-25)");
        ShipmentTracker tracker = new ShipmentTracker("TRACK-EG-2026-8812");
        tracker.attach(new ProximitySMSNotifier());
        tracker.attach(new CustomerEmailNotifier());
        tracker.attach(new LogisticsAuditObserver());

        System.out.println("Carrier Telemetry Update 1: Driver is 25 stops away (No alert expected):");
        tracker.updateTelemetry(25, "IN_TRANSIT");

        System.out.println("\nCarrier Telemetry Update 2: Driver is 10 stops away (Triggers Observers):");
        tracker.updateTelemetry(10, "APPROACHING");

        System.out.println("\n===============================================================");
        System.out.println("  ALL PATTERNS COMPILED & EXECUTED WITH ZERO ERRORS!          ");
        System.out.println("===============================================================");
    }
}
