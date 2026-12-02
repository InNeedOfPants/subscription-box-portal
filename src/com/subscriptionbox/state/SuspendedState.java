package com.subscriptionbox.state;

public class SuspendedState extends SubscriptionState {
    @Override
    public void pause(SubscriptionInstance context, int months) {
        throw new IllegalStateException("Suspended accounts cannot be paused.");
    }

    @Override
    public void resume(SubscriptionInstance context) {
        throw new IllegalStateException("Contact customer support to reactivate account.");
    }

    @Override
    public void handlePaymentFailure(SubscriptionInstance context) {
        System.out.println("[State: SUSPENDED] Account is already suspended.");
    }

    @Override
    public boolean canCustomize() {
        return false;
    }
}
