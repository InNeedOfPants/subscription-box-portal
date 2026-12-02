package com.subscriptionbox.state;

import java.time.LocalDate;
import java.util.UUID;

public class SubscriptionInstance {
    private final UUID subscriptionId;
    private SubscriptionState currentState;
    private int retryCounter;
    private LocalDate pausedUntil;

    public SubscriptionInstance() {
        this.subscriptionId = UUID.randomUUID();
        this.currentState = new ActiveState();
        this.retryCounter = 0;
        this.pausedUntil = null;
    }

    public void setState(SubscriptionState state) {
        this.currentState = state;
    }

    public void pause(int months) {
        currentState.pause(this, months);
    }

    public void resume() {
        currentState.resume(this);
    }

    public void handlePaymentFailure() {
        currentState.handlePaymentFailure(this);
    }

    public boolean canCustomize() {
        return currentState.canCustomize();
    }

    public void incrementRetryCounter() { this.retryCounter++; }
    public int getRetryCounter() { return this.retryCounter; }
    public void setPausedUntil(LocalDate date) { this.pausedUntil = date; }
    public LocalDate getPausedUntil() { return this.pausedUntil; }
    public UUID getSubscriptionId() { return this.subscriptionId; }
    public String getCurrentStateName() { return this.currentState.getClass().getSimpleName(); }
}
