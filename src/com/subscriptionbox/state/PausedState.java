package com.subscriptionbox.state;

public class PausedState extends SubscriptionState {
    @Override
    public void pause(SubscriptionInstance context, int months) {
        System.out.println("[State: PAUSED] Subscription is already paused.");
    }

    @Override
    public void resume(SubscriptionInstance context) {
        context.setPausedUntil(null);
        context.setState(new ActiveState());
        System.out.println("[State: PAUSED -> ACTIVE] Subscription successfully resumed.");
    }

    @Override
    public void handlePaymentFailure(SubscriptionInstance context) {
        System.out.println("[State: PAUSED] Billing engine skipped: Account is currently paused.");
    }

    @Override
    public boolean canCustomize() {
        return false;
    }
}
