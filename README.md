# Subscription Box Customization & Delivery Portal

**Course:** CS251 - Software Engineering 1  
**Project Idea:** Project 12 (Subscription Box Customization & Delivery Portal)  
**Implementation:** Gang of Four (GoF) Design Patterns in Java  

---

## Overview

This repository contains the object-oriented implementation for the core domain and behavioral patterns of the **Subscription Box Customization and Delivery Portal**.

The architecture strictly follows the **Clean Architecture / Package-by-Layer** pattern, decoupling the domain models from frameworks and persistence layers.

---

## Design Patterns Implemented

### 1. State Pattern (com.subscriptionbox.state)
**Context:** SubscriptionInstance
**Abstract State:** SubscriptionState
**Concrete States:** ActiveState, PausedState, RetryingPaymentState, SuspendedState
**Addressed Requirements:** FR-02 (Payment Failure Recovery), FR-03 (Pause/Resume Workflow).
**Benefit:** Eliminates complex switch/case statements and enforces legal lifecycle transitions.

### 2. Strategy Pattern (com.subscriptionbox.strategy)
**Context:** MonthlyBox
**Strategy Interface:** IShippingCostStrategy
**Concrete Strategies:** StandardParcelStrategy, LargeParcelStrategy, EcoConsolidatedStrategy
**Addressed Requirements:** FR-13 (Weight Constraints), FR-20 (Dimension Estimator), FR-29 (Eco-Shipping).
**Benefit:** Encapsulates dynamic shipping calculations into interchangeable algorithms adhering to the Open/Closed Principle.

### 3. Observer Pattern (com.subscriptionbox.observer)
**Subject Interface:** ISubject
**Concrete Subject:** ShipmentTracker
**Observer Interface:** IDeliveryObserver
**Concrete Observers:** ProximitySMSNotifier, CustomerEmailNotifier
**Addressed Requirements:** FR-25 (Last-Mile Proximity Notification Trigger).
**Benefit:** Decouples delivery telemetry updates from SMS, email, and logging notification channels.

---

## How to Run the Demo

To compile and run the comprehensive verification suite (Main.java):

bash
# Compile all packages
javac -d bin src/com/subscriptionbox/state/.java src/com/subscriptionbox/strategy/.java src/com/subscriptionbox/observer/.java src/com/subscriptionbox/.java

# Run the test suite
java -cp bin com.subscriptionbox.Main
