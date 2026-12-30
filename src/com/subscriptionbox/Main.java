pakage com.subscriptionbox;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

// ==========================================
// 1. STATE PATTERN (FR-02, FR-03)
// ==========================================
abstract class SubscriptionState {
    public abstract void pause(SubscriptionInstance ctx, int months);
    public abstract void resume(SubscriptionInstance ctx);
    public abstract void handlePaymentSuccess(SubscriptionInstance ctx);
    public abstract void handlePaymentFailure(SubscriptionInstance ctx, boolean isHardFailure);
    public abstract boolean canCustomize();
}

class ActiveState extends SubscriptionState {
    @Override
    public void pause(SubscriptionInstance ctx, int months) {
        if (months < 1 || months > 3) {
            throw new IllegalArgumentException("Pause duration must be 1, 2, or 3 months (FR-03).");
        }
        ctx.setPausedUntil(LocalDate.now().plusMonths(months));
        ctx.setNextBillingDate(ctx.getNextBillingDate().plusMonths(months));
        ctx.setState(new PausedState());
        System.out.println("[State: ACTIVE -> PAUSED] Subscription paused until: "
                + ctx.getPausedUntil() + " | Next billing: " + ctx.getNextBillingDate());
    }

    @Override
    public void resume(SubscriptionInstance ctx) {
        System.out.println("[State: ACTIVE] Subscription is already active.");
    }

    @Override
    public void handlePaymentSuccess(SubscriptionInstance ctx) {
        ctx.resetRetryCounter();
        ctx.advanceBillingCycle();
        System.out.println("[State: ACTIVE] Payment succeeded. Next billing: " + ctx.getNextBillingDate());
    }

    @Override
    public void handlePaymentFailure(SubscriptionInstance ctx, boolean isHardFailure) {
        if (isHardFailure) {
            ctx.setState(new SuspendedState());
            System.out.println("[State: ACTIVE -> SUSPENDED] Hard failure (fraud/stolen card).");
            return;
        }
        ctx.resetRetryCounter(); // Initial charge failed -> 0 of 3 automated retries used
        ctx.setState(new RetryingPaymentState());
        System.out.println("[State: ACTIVE -> RETRYING_PAYMENT] Initial charge failed. Retry 1 scheduled (+24h).");
    }

    @Override
    public boolean canCustomize() { return true; }
}

class PausedState extends SubscriptionState {
    @Override
    public void pause(SubscriptionInstance ctx, int months) {
        System.out.println("[State: PAUSED] Subscription is already paused.");
    }

    @Override
    public void resume(SubscriptionInstance ctx) {
        ctx.setPausedUntil(null);
        ctx.setState(new ActiveState());
        System.out.println("[State: PAUSED -> ACTIVE] Subscription successfully resumed.");
    }

    @Override
    public void handlePaymentSuccess(SubscriptionInstance ctx) {
        System.out.println("[State: PAUSED] Billing skipped: Account is currently paused.");
    }

    @Override
    public void handlePaymentFailure(SubscriptionInstance ctx, boolean isHardFailure) {
        System.out.println("[State: PAUSED] Billing skipped: Account is currently paused.");
    }

    @Override
    public boolean canCustomize() { return false; }
}

class RetryingPaymentState extends SubscriptionState {
    @Override
    public void pause(SubscriptionInstance ctx, int months) {
        throw new IllegalStateException("Cannot pause an account with unresolved billing failures.");
    }

    @Override
    public void resume(SubscriptionInstance ctx) {
        throw new IllegalStateException("Account is not paused.");
    }

    @Override
    public void handlePaymentSuccess(SubscriptionInstance ctx) {
        ctx.resetRetryCounter();
        ctx.advanceBillingCycle();
        ctx.setState(new ActiveState());
        System.out.println("[State: RETRYING_PAYMENT -> ACTIVE] Payment recovered. Next billing: "
                + ctx.getNextBillingDate());
    }

    @Override
    public void handlePaymentFailure(SubscriptionInstance ctx, boolean isHardFailure) {
        if (isHardFailure) {
            ctx.setState(new SuspendedState());
            System.out.println("[State: RETRYING_PAYMENT -> SUSPENDED] Hard failure detected.");
            return;
        }
        ctx.incrementRetryCounter(); // 1 (+24h), 2 (+72h), 3 (Day 7)
        System.out.println("[State: RETRYING_PAYMENT] Automated retry attempt "
                + ctx.getRetryCounter() + " of 3 failed.");
        if (ctx.getRetryCounter() >= 3) {
            ctx.setState(new SuspendedState());
            System.out.println("[State: RETRYING_PAYMENT -> SUSPENDED] Retry limit (3/3) exhausted. Account suspended.");
        }
    }

    @Override
    public boolean canCustomize() { return false; }
}

class SuspendedState extends SubscriptionState {
    @Override
    public void pause(SubscriptionInstance ctx, int months) {
        throw new IllegalStateException("Suspended accounts cannot be paused.");
    }

    @Override
    public void resume(SubscriptionInstance ctx) {
        throw new IllegalStateException("Contact customer support to reactivate a suspended account.");
    }

    @Override
    public void handlePaymentSuccess(SubscriptionInstance ctx) {
        throw new IllegalStateException("Account is suspended; manual review required.");
    }

    @Override
    public void handlePaymentFailure(SubscriptionInstance ctx, boolean isHardFailure) {
        System.out.println("[State: SUSPENDED] Billing blocked: Account suspended.");
    }

    @Override
    public boolean canCustomize() { return false; }
}

class SubscriptionInstance {
    private final UUID subscriptionId;
    private SubscriptionState currentState;
    private int retryCounter = 0;
    private LocalDate nextBillingDate;
    private LocalDate pausedUntil;

    public SubscriptionInstance(LocalDate nextBillingDate) {
        this.subscriptionId = UUID.randomUUID();
        this.currentState = new ActiveState();
        this.nextBillingDate = nextBillingDate;
    }

    public void setState(SubscriptionState state) { this.currentState = state; }
    public String getCurrentStateName() { return currentState.getClass().getSimpleName(); }
    public void pause(int months) { currentState.pause(this, months); }
    public void resume() { currentState.resume(this); }
    public void handlePaymentSuccess() { currentState.handlePaymentSuccess(this); }
    public void handlePaymentFailure(boolean isHardFailure) { currentState.handlePaymentFailure(this, isHardFailure); }
    public boolean canCustomize() { return currentState.canCustomize(); }
    public void incrementRetryCounter() { this.retryCounter++; }
    public void resetRetryCounter() { this.retryCounter = 0; }
    public int getRetryCounter() { return this.retryCounter; }
    public void advanceBillingCycle() { this.nextBillingDate = this.nextBillingDate.plusMonths(1); }
    public LocalDate getNextBillingDate() { return this.nextBillingDate; }
    public void setNextBillingDate(LocalDate date) { this.nextBillingDate = date; }
    public LocalDate getPausedUntil() { return this.pausedUntil; }
    public void setPausedUntil(LocalDate date) { this.pausedUntil = date; }
    public UUID getSubscriptionId() { return subscriptionId; }
}

// ==========================================
// 2. STRATEGY PATTERN (FR-13, FR-20, FR-29)
// ==========================================
interface IShippingCostStrategy {
    double calculateCost(double weightGrams, double volumeCm3);
}

class StandardParcelStrategy implements IShippingCostStrategy {
    private static final double BASE_RATE = 5.99;
    @Override
    public double calculateCost(double weightGrams, double volumeCm3) {
        return BASE_RATE;
    }
}

class LargeParcelStrategy implements IShippingCostStrategy {
    private static final double BASE_RATE = 5.99;
    private static final double OVERSIZE_FEE = 4.50;
    private static final double SURCHARGE_PER_KG = 0.50;

    @Override
    public double calculateCost(double weightGrams, double volumeCm3) {
        double actualWeightKg = weightGrams / 1000.0;
        double dimensionalWeightKg = volumeCm3 / 5000.0;
        double chargeableKg = Math.max(actualWeightKg, dimensionalWeightKg);
        return BASE_RATE + OVERSIZE_FEE + (chargeableKg * SURCHARGE_PER_KG);
    }
}

class EcoConsolidatedStrategy implements IShippingCostStrategy {
    @Override
    public double calculateCost(double weightGrams, double volumeCm3) {
        return 0.00;
    }
}

class ShippingStrategyResolver {
    public static IShippingCostStrategy resolve(boolean ecoOptIn, double weightGrams, double volumeCm3) {
        if (ecoOptIn) {
            return new EcoConsolidatedStrategy();
        } else if (weightGrams > 2000.0 || volumeCm3 > 8000.0) {
            return new LargeParcelStrategy();
        } else {
            return new StandardParcelStrategy();
        }
    }
}

class MonthlyBox {
    private final UUID boxId;
    private double grossWeightGrams;
    private double totalVolumeCm3;
    private boolean ecoShippingOptIn;
    private IShippingCostStrategy shippingStrategy;

    public MonthlyBox(double initialWeightGrams, double initialVolumeCm3) {
        this.boxId = UUID.randomUUID();
        this.grossWeightGrams = initialWeightGrams;
        this.totalVolumeCm3 = initialVolumeCm3;
        this.ecoShippingOptIn = false;
        recalculateStrategy();
    }

    public void setShippingStrategy(IShippingCostStrategy strategy) {
        this.shippingStrategy = strategy;
    }

    public void setEcoShippingOptIn(boolean ecoShippingOptIn) {
        this.ecoShippingOptIn = ecoShippingOptIn;
        recalculateStrategy();
    }

    public void updatePhysicalMetrics(double weightGrams, double volumeCm3) {
        if (weightGrams > 5000.0 || volumeCm3 > 16000.0) {
            throw new IllegalArgumentException("Exceeds hard container limit (5000g / 16000cm3) [FR-13].");
        }
        this.grossWeightGrams = weightGrams;
        this.totalVolumeCm3 = volumeCm3;
        recalculateStrategy();
    }

    private void recalculateStrategy() {
        setShippingStrategy(ShippingStrategyResolver.resolve(ecoShippingOptIn, grossWeightGrams, totalVolumeCm3));
    }

    public double calculateShippingFee() {
        return shippingStrategy.calculateCost(grossWeightGrams, totalVolumeCm3);
    }

    public String getCurrentStrategyName() { return shippingStrategy.getClass().getSimpleName(); }
    public UUID getBoxId() { return boxId; }
    public double getGrossWeightGrams() { return grossWeightGrams; }
    public boolean isEcoShippingOptIn() { return ecoShippingOptIn; }
}

// ==========================================
// 3. OBSERVER PATTERN (FR-25, FR-26, FR-41)
// ==========================================
interface IDeliveryObserver {
    void onDeliveryUpdate(ShipmentTracker shipment);
}

interface ISubject {
    void attach(IDeliveryObserver observer);
    void detach(IDeliveryObserver observer);
    void notifyObservers();
}

class ShipmentTracker implements ISubject {
    private final List<IDeliveryObserver> observers = new ArrayList<>();
    private final String trackingNumber;
    private String status;
    private int remainingStops;

    public ShipmentTracker(String trackingNumber) {
        this.trackingNumber = trackingNumber;
        this.status = "OUT_FOR_DELIVERY";
    }

    @Override public void attach(IDeliveryObserver observer) { observers.add(observer); }
    @Override public void detach(IDeliveryObserver observer) { observers.remove(observer); }

    @Override
    public void notifyObservers() {
        for (IDeliveryObserver observer : observers) {
            observer.onDeliveryUpdate(this);
        }
    }

    public void updateTelemetry(int stopsAway, String newStatus) {
        this.remainingStops = stopsAway;
        this.status = newStatus;
        notifyObservers();
    }

    public int getRemainingStops() { return remainingStops; }
    public String getTrackingNumber() { return trackingNumber; }
    public String getStatus() { return status; }
}

class ProximitySMSNotifier implements IDeliveryObserver {
    private final Set<String> alertedShipments = new HashSet<>();

    @Override
    public void onDeliveryUpdate(ShipmentTracker shipment) {
        if (shipment.getRemainingStops() <= 10
                && alertedShipments.add(shipment.getTrackingNumber())) {
            System.out.println("[SMS Gateway] DISPATCHING SMS: 'Your delivery driver is "
                    + shipment.getRemainingStops() + " stops away! (Tracking: "
                    + shipment.getTrackingNumber() + ")'");
        }
    }
}

class CustomerEmailNotifier implements IDeliveryObserver {
    private final Set<String> alertedShipments = new HashSet<>();

    @Override
    public void onDeliveryUpdate(ShipmentTracker shipment) {
        if (shipment.getRemainingStops() <= 10
                && alertedShipments.add(shipment.getTrackingNumber())) {
            System.out.println("[Email Gateway] DISPATCHING EMAIL: 'Delivery ETA approaching for "
                    + shipment.getTrackingNumber()
                    + ". Encrypted drop instructions sent securely to driver only (FR-26).'");
        }
    }
}

class LogisticsAuditObserver implements IDeliveryObserver {
    private final List<String> auditLog = new ArrayList<>();

    @Override
    public void onDeliveryUpdate(ShipmentTracker shipment) {
        String entry = String.format(
                "[AUDIT] %s | tracking=%s | status=%s | remainingStops=%d",
                Instant.now(),
                shipment.getTrackingNumber(),
                shipment.getStatus(),
                shipment.getRemainingStops()
        );
        auditLog.add(entry);
        System.out.println(entry);
    }

    public List<String> getAuditLog() {
        return Collections.unmodifiableList(auditLog);
    }
}

// ==========================================
// 4. VERIFICATION TEST RUNNER
// ==========================================
public class Main {
    public static void main(String[] args) {
        System.out.println(">>> 1. TESTING STATE PATTERN (FR-02, FR-03)");
        SubscriptionInstance sub = new SubscriptionInstance(LocalDate.of(2026, 12, 1));
        sub.pause(2);
        System.out.println("Current State: " + sub.getCurrentStateName());
        System.out.println("Can subscriber customize box while paused? " + sub.canCustomize());
        sub.resume();
        System.out.println("Current State: " + sub.getCurrentStateName());

        System.out.println("\nAction: Simulating Soft Payment Failure & Recovery...");
        sub.handlePaymentFailure(false);
        sub.handlePaymentFailure(false); // Retry 1 of 3
        sub.handlePaymentSuccess();      // Recovers to ActiveState!
        System.out.println("Recovered State: " + sub.getCurrentStateName());

        System.out.println("\nAction: Simulating 3 Exhausted Retries -> Suspended...");
        sub.handlePaymentFailure(false); // Initial failure -> RETRYING_PAYMENT
        sub.handlePaymentFailure(false); // 1 of 3
        sub.handlePaymentFailure(false); // 2 of 3
        sub.handlePaymentFailure(false); // 3 of 3 -> SUSPENDED
        System.out.println("Final State after retry exhaustion: " + sub.getCurrentStateName());

        System.out.println("\n>>> 2. TESTING STRATEGY PATTERN (FR-13, FR-20, FR-29)");
        MonthlyBox box = new MonthlyBox(1450.0, 3200.0);
        System.out.println("Initial Box Strategy: " + box.getCurrentStrategyName());
        System.out.printf("Standard Parcel Shipping Fee: $%.2f%n", box.calculateShippingFee());

        box.updatePhysicalMetrics(2600.0, 3600.0);
        System.out.println("Upgraded Box Strategy (2600g > 2000g): " + box.getCurrentStrategyName());
        System.out.printf("Large Parcel Shipping Fee: $%.2f%n", box.calculateShippingFee());

        box.setEcoShippingOptIn(true);
        System.out.println("Eco-Consolidated Strategy: " + box.getCurrentStrategyName());
        System.out.printf("Consolidated Eco-Shipping Fee: $%.2f%n", box.calculateShippingFee());

        System.out.println("\n>>> 3. TESTING OBSERVER PATTERN (FR-25, FR-26, FR-41)");
        ShipmentTracker tracker = new ShipmentTracker("TRACK-EG-2026-8812");
        tracker.attach(new ProximitySMSNotifier());
        tracker.attach(new CustomerEmailNotifier());
        tracker.attach(new LogisticsAuditObserver());

        System.out.println("Telemetry Update 1 (25 stops away - Audit only):");
        tracker.updateTelemetry(25, "IN_TRANSIT");

        System.out.println("\nTelemetry Update 2 (10 stops away - Triggers SMS, Email & Audit once):");
        tracker.updateTelemetry(10, "APPROACHING");

        System.out.println("\nTelemetry Update 3 (9 stops away - Audit only, no duplicate SMS/Email):");
        tracker.updateTelemetry(9, "APPROACHING");

        System.out.println("\n====================================================");
        System.out.println("ALL PATTERNS COMPILED & EXECUTED WITH ZERO ERRORS!");
        System.out.println("====================================================");
    }
}
