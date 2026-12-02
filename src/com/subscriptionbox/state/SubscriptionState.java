package com.subscriptionbox.state;

public abstract class SubscriptionState {
    public abstract void pause(SubscriptionInstance context, int months);
    public abstract void resume(SubscriptionInstance context);
    public abstract void handlePaymentFailure(SubscriptionInstance context);
    public abstract boolean canCustomize();
}
