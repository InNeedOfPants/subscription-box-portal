package com.subscriptionbox.state;

import java.time.LocalDate;

public class ActiveState extends SubscriptionState {
    @Override
    public void pause(SubscriptionInstance context, int months) {
        context.setPausedUntil(LocalDate.now().plusMonths(months));
        context.setState(new PausedState());
        System.out.println("[State: ACTIVE -> PAUSED] Subscription paused until: " + context.getPausedUntil());
    }

    @Override
    public void resume(SubscriptionInstance context) {
        System.out.println("[State: ACTIVE] Subscription is already active.");
    }

    @Override
    public void handlePaymentFailure(SubscriptionInstance context) {
        context.incrementRetryCounter();
        context.setState(new RetryingPaymentState());
        System.out.println("[State: ACTIVE -> RETRYING_PAYMENT] Charge failed on attempt " 
            + context.getRetryCounter() + " of 3.");
    }

    @Override
    public boolean canCustomize() {
        return true;
    }
}
